package com.bank.poc.gateway.service;

import com.bank.poc.gateway.dto.TransactionRequest;
import com.bank.poc.gateway.dto.TransactionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * GatewayService handles validation and routing to System 2
 * 
 * Validation:
 * - Card number must start with '4'
 * - PIN must not be empty
 * - Amount must be positive
 * - Type must be 'withdraw' or 'topup'
 */
@Service
@RequiredArgsConstructor
public class GatewayService {
    
    private final RestTemplate restTemplate;
    
    @Value("${system2.url:http://localhost:8082/api/v1}")
    private String system2Url;
    
    /**
     * Validate transaction request
     * Returns error response if validation fails, null if valid
     */
    public TransactionResponse validateTransaction(TransactionRequest request) {
        TransactionResponse error = new TransactionResponse();
        
        // Validate card number
        if (request.getCardNumber() == null || request.getCardNumber().isEmpty()) {
            error.setSuccess(false);
            error.setMessage("Card number is required");
            error.setReason("Card number is required");
            return error;
        }
        
        // Validate card range (must start with '4')
        if (!request.getCardNumber().startsWith("4")) {
            error.setSuccess(false);
            error.setMessage("Card range not supported");
            error.setReason("Only cards starting with '4' (Visa) are supported");
            return error;
        }
        
        // Validate card number format (should be 16 digits for Visa)
        if (!request.getCardNumber().matches("^4[0-9]{15}$")) {
            error.setSuccess(false);
            error.setMessage("Invalid card number format");
            error.setReason("Card number must be 16 digits starting with 4");
            return error;
        }
        
        // Validate PIN
        if (request.getPin() == null || request.getPin().isEmpty()) {
            error.setSuccess(false);
            error.setMessage("PIN is required");
            error.setReason("PIN is required");
            return error;
        }
        
        // Validate amount
        if (request.getAmount() <= 0) {
            error.setSuccess(false);
            error.setMessage("Invalid amount");
            error.setReason("Amount must be positive (> 0)");
            return error;
        }
        
        // Validate transaction type
        if (request.getType() == null || request.getType().isEmpty()) {
            error.setSuccess(false);
            error.setMessage("Transaction type is required");
            error.setReason("Type must be 'withdraw' or 'topup'");
            return error;
        }
        
        if (!("withdraw".equalsIgnoreCase(request.getType()) || "topup".equalsIgnoreCase(request.getType()))) {
            error.setSuccess(false);
            error.setMessage("Invalid transaction type");
            error.setReason("Type must be 'withdraw' or 'topup'");
            return error;
        }
        
        // All validations passed
        return null;
    }
    
    /**
     * Route transaction to System 2 for processing
     */
    public TransactionResponse routeToSystem2(TransactionRequest request) {
        try {
            String url = system2Url + "/process";
            TransactionResponse response = restTemplate.postForObject(url, request, TransactionResponse.class);
            return response != null ? response : createErrorResponse("No response from System 2");
        } catch (Exception e) {
            System.err.println("Error calling System 2: " + e.getMessage());
            return createErrorResponse("Failed to process transaction: " + e.getMessage());
        }
    }
    
    /**
     * Helper to create error response
     */
    private TransactionResponse createErrorResponse(String message) {
        TransactionResponse response = new TransactionResponse();
        response.setSuccess(false);
        response.setMessage(message);
        response.setReason(message);
        return response;
    }
}
