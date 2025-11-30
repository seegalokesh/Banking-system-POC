package com.bank.poc.core.service;

import com.bank.poc.core.dto.CardResponse;
import com.bank.poc.core.dto.TransactionHistoryDTO;
import com.bank.poc.core.dto.TransactionRequest;
import com.bank.poc.core.dto.TransactionResponse;
import com.bank.poc.core.entity.Card;
import com.bank.poc.core.entity.TransactionRecord;
import com.bank.poc.core.repository.CardRepository;
import com.bank.poc.core.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * CardService handles all card and transaction processing logic
 * Critical: PIN hashing and verification for security
 */
@Service
@RequiredArgsConstructor
public class CardService {
    
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    
    /**
     * Hash a PIN using SHA-256
     * CRITICAL: Always hash pins before comparison - NEVER store plain text
     */
    public String hashPin(String pin) {
        return DigestUtils.sha256Hex(pin);
    }
    
    /**
     * Process a transaction (withdraw or topup)
     * Validates card, PIN, balance, and updates accordingly
     */
    public TransactionResponse processTransaction(TransactionRequest request) {
        TransactionResponse response = new TransactionResponse();
        
        // Step 1: Validate input
        if (!isValidTransactionType(request.getType())) {
            return failedResponse(response, "Invalid transaction type. Must be 'withdraw' or 'topup'", 0);
        }
        
        if (request.getAmount() <= 0) {
            return failedResponse(response, "Invalid amount. Must be positive", 0);
        }
        
        // Step 2: Find card
        Optional<Card> cardOpt = cardRepository.findById(request.getCardNumber());
        if (cardOpt.isEmpty()) {
            recordFailedTransaction(request, "Invalid card", 0);
            return failedResponse(response, "Card not found", 0);
        }
        
        Card card = cardOpt.get();
        
        // Step 3: Check if card is active
        if (!card.isActive()) {
            recordFailedTransaction(request, "Card is inactive", card.getBalance());
            return failedResponse(response, "Card is inactive", card.getBalance());
        }
        
        // Step 4: Validate PIN
        if (request.getPin() == null || request.getPin().isBlank()) {
            recordFailedTransaction(request, "Invalid PIN", card.getBalance());
            return failedResponse(response, "Invalid PIN", card.getBalance());
        }

        String inputPinHash = hashPin(request.getPin());
        if (card.getPinHash() == null || !card.getPinHash().equals(inputPinHash)) {
            recordFailedTransaction(request, "Invalid PIN", card.getBalance());
            return failedResponse(response, "Invalid PIN", card.getBalance());
        }
        
        // Step 5: Process withdrawal (check balance)
        if ("withdraw".equalsIgnoreCase(request.getType())) {
            if (card.getBalance() < request.getAmount()) {
                recordFailedTransaction(request, "Insufficient balance", card.getBalance());
                return failedResponse(response, "Insufficient balance", card.getBalance());
            }
            card.setBalance(card.getBalance() - request.getAmount());
        } else if ("topup".equalsIgnoreCase(request.getType())) {
            // Process topup
            card.setBalance(card.getBalance() + request.getAmount());
        }
        
        // Step 6: Save updated card
        cardRepository.save(card);
        
        // Step 7: Record successful transaction
        TransactionRecord record = new TransactionRecord();
        record.setCardNumber(request.getCardNumber());
        record.setTransactionType(request.getType());
        record.setAmount(request.getAmount());
        record.setTimestamp(LocalDateTime.now());
        record.setStatus("SUCCESS");
        record.setReason("Transaction processed successfully");
        record.setBalanceAfter(card.getBalance());
        transactionRepository.save(record);
        
        // Step 8: Return success response
        response.setSuccess(true);
        response.setMessage("Transaction processed successfully");
        response.setNewBalance(card.getBalance());
        response.setTransactionId(record.getId());
        return response;
    }
    
    /**
     * Get card balance and info (requires PIN verification)
     */
    public CardResponse getCardInfo(String cardNumber, String pin) {
        Optional<Card> cardOpt = cardRepository.findById(cardNumber);
        if (cardOpt.isEmpty()) {
            return null;
        }
        
        Card card = cardOpt.get();
        
        // Verify PIN before returning sensitive info
        if (pin == null || pin.isBlank()) {
            return null;
        }

        String inputPinHash = hashPin(pin);
        if (card.getPinHash() == null || !card.getPinHash().equals(inputPinHash)) {
            return null; // Invalid PIN
        }
        
        return new CardResponse(
            card.getCardNumber(),
            card.getBalance(),
            card.getCustomerName(),
            card.isActive()
        );
    }
    
    /**
     * Get transaction history for a specific card (requires PIN verification)
     */
    public List<TransactionHistoryDTO> getTransactionHistory(String cardNumber, String pin) {
        // Verify card and PIN
        CardResponse cardInfo = getCardInfo(cardNumber, pin);
        if (cardInfo == null) {
            return List.of(); // Invalid card or PIN
        }
        
        return transactionRepository.findByCardNumber(cardNumber).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Get ALL transactions (for admin use only)
     */
    public List<TransactionHistoryDTO> getAllTransactions() {
        return transactionRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Helper: Validate transaction type
     */
    private boolean isValidTransactionType(String type) {
        return type != null && 
               ("withdraw".equalsIgnoreCase(type) || "topup".equalsIgnoreCase(type));
    }
    
    /**
     * Helper: Create failed response
     */
    private TransactionResponse failedResponse(TransactionResponse response, String message, double balance) {
        response.setSuccess(false);
        response.setMessage(message);
        response.setReason(message);
        response.setNewBalance(balance);
        return response;
    }
    
    /**
     * Helper: Record failed transactions for audit trail
     */
    private void recordFailedTransaction(TransactionRequest request, String reason, double balanceAfter) {
        TransactionRecord record = new TransactionRecord();
        record.setCardNumber(request.getCardNumber());
        record.setTransactionType(request.getType());
        record.setAmount(request.getAmount());
        record.setTimestamp(LocalDateTime.now());
        record.setStatus("FAILED");
        record.setReason(reason);
        record.setBalanceAfter(balanceAfter);
        transactionRepository.save(record);
    }
    
    /**
     * Helper: Convert TransactionRecord to DTO
     */
    private TransactionHistoryDTO convertToDTO(TransactionRecord record) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return new TransactionHistoryDTO(
            record.getId(),
            record.getCardNumber(),
            record.getTransactionType(),
            record.getAmount(),
            record.getTimestamp().format(formatter),
            record.getStatus(),
            record.getReason(),
            (double) record.getBalanceAfter()
        );
    }
}
