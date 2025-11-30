package com.bank.poc.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CardResponse DTO for returning card balance and info
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardResponse {
    private String cardNumber;
    private double balance;
    private String customerName;
    private boolean active;
}
