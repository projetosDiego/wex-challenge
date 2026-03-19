package com.wex.challenge.service;

import com.wex.challenge.domain.Transaction;
import com.wex.challenge.dto.TransactionRequestDto;
import com.wex.challenge.dto.TransactionResponseDto;
import com.wex.challenge.dto.TransactionViewDto;
import com.wex.challenge.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionResponseDto createTransaction(TransactionRequestDto request) {

        BigDecimal roundedAmount = request.amount().setScale(2, RoundingMode.HALF_UP);

        boolean exists = transactionRepository.existsByDescriptionAndTransactionDateAndAmount(
                request.description(),
                request.transactionDate(),
                roundedAmount
        );

        if (exists) {
            throw new IllegalArgumentException(
                    "Transaction already exists with same description, date and amount"
            );
        }

        Transaction transaction = new Transaction(
                request.description(),
                request.transactionDate(),
                roundedAmount
        );

        Transaction saved = transactionRepository.save(transaction);

        return new TransactionResponseDto(
                saved.getId(),
                saved.getDescription(),
                saved.getTransactionDate(),
                saved.getAmount()
        );
    }

    public List<TransactionViewDto> getDashboardTransactions() {
        return transactionRepository.findAllByOrderByTransactionDateDesc()
                .stream()
                .map(t -> new TransactionViewDto(
                        t.getId(),
                        t.getDescription(),
                        t.getTransactionDate(),
                        t.getAmount()))
                .toList();
    }
}
