package com.wex.challenge.repository;

import com.wex.challenge.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findAllByOrderByTransactionDateDesc();

    boolean existsByDescriptionAndTransactionDateAndAmount(
            String description,
            LocalDate transactionDate,
            BigDecimal amount
    );
}
