package com.bank.poc.core.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * TransactionRecord Entity logs all transaction attempts in the system
 * Used for audit trail and admin monitoring
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String cardNumber;      // Card initiating the transaction
    
    private String transactionType; // "withdraw" or "topup"
    
    private double amount;          // Transaction amount
    
    private LocalDateTime timestamp;// When transaction occurred
    
    private String status;          // "SUCCESS" or "FAILED"
    
    private String reason;          // Why transaction succeeded/failed
    
    private double balanceAfter;    // Card balance after transaction
}
