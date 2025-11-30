package com.bank.poc.gateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TransactionRequest DTO for System 1
 * Receives requests from frontend and validates before routing to System 2
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {
    private String cardNumber;  // Must start with '4'
    private String pin;         // Will be passed to System 2
    private double amount;      // Must be > 0
    private String type;        // "withdraw" or "topup"
}
