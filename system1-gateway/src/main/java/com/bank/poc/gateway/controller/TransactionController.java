package com.bank.poc.gateway.controller;

import com.bank.poc.gateway.dto.TransactionRequest;
import com.bank.poc.gateway.dto.TransactionResponse;
import com.bank.poc.gateway.service.GatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * TransactionController in System 1 (Gateway)
 * Entry point for all transaction requests
 * Port: 8081
 * 
 * Flow:
 * 1. Receive transaction request
 * 2. Validate card range (must start with '4')
 * 3. Validate transaction parameters
 * 4. Route to System 2 (/process endpoint)
 * 5. Return response to client
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TransactionController {
    
    private final GatewayService gatewayService;
    
    /**
     * POST /transaction
     * Main endpoint for processing transactions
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
    @PostMapping("/transaction")
    public ResponseEntity<TransactionResponse> handleTransaction(@RequestBody TransactionRequest request) {
        // Step 1: Validate request
        TransactionResponse validationError = gatewayService.validateTransaction(request);
        if (validationError != null) {
            return ResponseEntity.badRequest().body(validationError);
        }
        
        // Step 2: Route to System 2
        TransactionResponse response = gatewayService.routeToSystem2(request);
        
        // Step 3: Return response
        return response.isSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("System 1 - Gateway is running");
    }
}
