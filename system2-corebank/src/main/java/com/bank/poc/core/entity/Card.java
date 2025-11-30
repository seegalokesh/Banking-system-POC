package com.bank.poc.core.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Card Entity represents a bank card with authentication and balance information
 * PIN is always stored as SHA-256 hash for security
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card {
    
    @Id
    private String cardNumber;      // e.g., "4123456789012345"
    
    private String pinHash;         // SHA-256 hash of PIN (never store plain text)
    
    private double balance;         // Current account balance
    
    private String customerName;    // Customer's full name
    
    private boolean active;         // Whether the card is active/usable
    
    // For audit purposes only
    private long createdAt;         // Timestamp of card creation
}
