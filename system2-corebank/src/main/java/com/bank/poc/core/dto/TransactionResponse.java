package com.bank.poc.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TransactionResponse DTO for API responses
 * Provides transaction result with status and reason
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private boolean success;        // Was transaction successful?
    private String message;         // Human-readable message
    private String reason;          // Reason for failure (if any)
    private double newBalance;      // Updated balance (if successful)
    private Long transactionId;     // ID of recorded transaction
}
