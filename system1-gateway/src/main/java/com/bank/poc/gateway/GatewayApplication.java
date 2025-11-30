package com.bank.poc.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * GatewayApplication - System 1 (Transaction Gateway)
 * Runs on port 8081
 * 
 * Responsibilities:
 * - Accept transaction requests
 * - Validate card range (only cards starting with '4')
 * - Route valid transactions to System 2
 */
@SpringBootApplication
public class GatewayApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
    
    /**
     * RestTemplate bean for making HTTP calls to System 2
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
