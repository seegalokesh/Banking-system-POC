package com.bank.poc.gateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TransactionResponse DTO for System 1
 * Passes through response from System 2
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private boolean success;
    private String message;
    private String reason;
    private double newBalance;
    private Long transactionId;
}
