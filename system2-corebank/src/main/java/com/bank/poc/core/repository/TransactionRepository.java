package com.bank.poc.core.repository;

import com.bank.poc.core.entity.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * TransactionRepository for CRUD operations on TransactionRecord entity
 */
@Repository
public interface TransactionRepository extends JpaRepository<TransactionRecord, Long> {
    // Find all transactions for a specific card
    List<TransactionRecord> findByCardNumber(String cardNumber);
}
