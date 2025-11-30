package com.bank.poc.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TransactionRequest DTO for incoming transaction requests
 * Both System 1 and System 2 use this format
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {
    private String cardNumber;  // Card number (must start with '4')
    private String pin;         // Plain-text PIN (will be hashed for verification)
    private double amount;      // Transaction amount (must be > 0)
    private String type;        // "withdraw" or "topup"
}
