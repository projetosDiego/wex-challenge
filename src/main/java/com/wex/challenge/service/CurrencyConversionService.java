package com.wex.challenge.service;

import com.wex.challenge.domain.Transaction;
import com.wex.challenge.dto.ConvertedTransactionResponseDto;
import com.wex.challenge.exception.TransactionNotFoundException;
import com.wex.challenge.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class CurrencyConversionService {

    private static final int SCALE = 2;

    private final TransactionRepository transactionRepository;
    private final ExchangeRateService exchangeRateService;

    public CurrencyConversionService(
            TransactionRepository transactionRepository,
            ExchangeRateService exchangeRateService
    ) {
        this.transactionRepository = transactionRepository;
        this.exchangeRateService = exchangeRateService;
    }

    public ConvertedTransactionResponseDto convertTransaction(
            UUID transactionId,
            String targetCurrency
    ) {

        if (targetCurrency == null || targetCurrency.isBlank()) {
            throw new IllegalArgumentException("Target currency must be provided");
        }

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found"));

        BigDecimal exchangeRate = exchangeRateService.getExchangeRate(
                targetCurrency,
                transaction.getTransactionDate()
        );

        BigDecimal originalUsd = normalizeCurrency(transaction.getAmount());

        BigDecimal convertedAmount = normalizeCurrency(
                originalUsd.multiply(exchangeRate)
        );

        return new ConvertedTransactionResponseDto(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getTransactionDate(),
                originalUsd,
                exchangeRate,
                convertedAmount
        );
    }

    private BigDecimal normalizeCurrency(BigDecimal value) {
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }
}