package com.bank.poc.core.controller;

import com.bank.poc.core.dto.TransactionRequest;
import com.bank.poc.core.dto.TransactionResponse;
import com.bank.poc.core.dto.TransactionHistoryDTO;
import com.bank.poc.core.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ProcessingController in System 2 (Core Bank)
 * Handles transaction processing, validation, and card operations
 * Port: 8082
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProcessingController {
    
    private final CardService cardService;
    
    /**
     * POST /process
     * Process a transaction (withdraw or topup)
     * 
     * Request Body:
     * {
     *   "cardNumber": "4123456789012345",
     *   "pin": "1234",
     *   "amount": 50.0,
     *   "type": "withdraw"
     * }
     * 
     * Response:
     * {
     *   "success": true,
     *   "message": "Transaction processed successfully",
     *   "newBalance": 950.0,
     *   "transactionId": 1
     * }
     */
    @PostMapping("/process")
    public ResponseEntity<TransactionResponse> processTransaction(@RequestBody TransactionRequest request) {
        // Validate request
        if (request.getCardNumber() == null || request.getCardNumber().isEmpty()) {
            TransactionResponse response = new TransactionResponse();
            response.setSuccess(false);
            response.setMessage("Card number is required");
            return ResponseEntity.badRequest().body(response);
        }
        
        if (request.getPin() == null || request.getPin().isEmpty()) {
            TransactionResponse response = new TransactionResponse();
            response.setSuccess(false);
            response.setMessage("PIN is required");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Process transaction
        TransactionResponse response = cardService.processTransaction(request);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * GET /transactions/{cardNumber}
     * Get transaction history for a specific card
     * Requires PIN verification for security
     * 
     * Query Parameters:
     * - pin: Customer's PIN
     * 
     * Response:
     * [
     *   {
     *     "id": 1,
     *     "cardNumber": "4123456789012345",
     *     "transactionType": "withdraw",
     *     "amount": 50.0,
     *     "timestamp": "2024-11-30 10:30:45",
     *     "status": "SUCCESS",
     *     "reason": "Transaction processed successfully",
     *     "balanceAfter": 950.0
     *   }
     * ]
     */
    @GetMapping("/transactions/{cardNumber}")
    public ResponseEntity<?> getTransactionHistory(
            @PathVariable String cardNumber,
            @RequestParam String pin) {
        
        if (pin == null || pin.isEmpty()) {
            return ResponseEntity.badRequest().body("PIN is required");
        }
        
        List<TransactionHistoryDTO> history = cardService.getTransactionHistory(cardNumber, pin);
        
        // If empty list returned, it means invalid card or PIN
        if (history.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid card number or PIN");
        }
        
        return ResponseEntity.ok(history);
    }
    
    /**
     * GET /admin/transactions
     * Get ALL transactions in the system (for admin only)
     * In real system, this would require authentication/authorization
     * 
     * Response: Same format as /transactions/{cardNumber}
     */
    @GetMapping("/admin/transactions")
    public ResponseEntity<List<TransactionHistoryDTO>> getAllTransactions() {
        List<TransactionHistoryDTO> allTransactions = cardService.getAllTransactions();
        return ResponseEntity.ok(allTransactions);
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("System 2 - Core Bank is running");
    }
}
