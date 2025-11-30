package com.bank.poc.core.repository;

import com.bank.poc.core.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * CardRepository for CRUD operations on Card entity
 */
@Repository
public interface CardRepository extends JpaRepository<Card, String> {
    // JpaRepository provides findById, save, findAll, delete, etc.
}
