package com.bank.poc.core;

import com.bank.poc.core.entity.Card;
import com.bank.poc.core.repository.CardRepository;
import com.bank.poc.core.service.CardService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * CoreBankApplication - System 2 (Core Banking)
 * Runs on port 8082
 * 
 * Initializes test data on startup:
 * - Card: 4123456789012345, PIN: 1234, Balance: 1000.00
 * - Card: 4111111111111111, PIN: 5678, Balance: 2000.00
 */
@SpringBootApplication
public class CoreBankApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoreBankApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(CardRepository cardRepo, CardService cardService) {
        return args -> {
            // Clear existing data
            cardRepo.deleteAll();
            
            // Create test card 1
            if (!cardRepo.existsById("4123456789012345")) {
                Card card1 = new Card();
                card1.setCardNumber("4123456789012345");
                card1.setPinHash(cardService.hashPin("1234"));
                card1.setBalance(1000.0);
                card1.setCustomerName("John Doe");
                card1.setActive(true);
                card1.setCreatedAt(System.currentTimeMillis());
                cardRepo.save(card1);
                System.out.println("✓ Seeded Card 1: 4123456789012345 (PIN: 1234, Balance: $1000.00)");
            }
            
            // Create test card 2
            if (!cardRepo.existsById("4111111111111111")) {
                Card card2 = new Card();
                card2.setCardNumber("4111111111111111");
                card2.setPinHash(cardService.hashPin("5678"));
                card2.setBalance(2000.0);
                card2.setCustomerName("Jane Smith");
                card2.setActive(true);
                card2.setCreatedAt(System.currentTimeMillis());
                cardRepo.save(card2);
                System.out.println("✓ Seeded Card 2: 4111111111111111 (PIN: 5678, Balance: $2000.00)");
            }
        };
    }
}
