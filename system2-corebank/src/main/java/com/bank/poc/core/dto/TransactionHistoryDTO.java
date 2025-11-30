package com.bank.poc.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TransactionHistoryDTO for returning transaction details
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistoryDTO {
    private Long id;
    private String cardNumber;
    private String transactionType;
    private double amount;
    private String timestamp;
    private String status;
    private String reason;
    private double balanceAfter;
}
