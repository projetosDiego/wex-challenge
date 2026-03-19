package com.wex.challenge.service;

import com.wex.challenge.domain.Transaction;
import com.wex.challenge.dto.ConvertedTransactionResponseDto;
import com.wex.challenge.exception.TransactionNotFoundException;
import com.wex.challenge.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CurrencyConversionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private ExchangeRateService exchangeRateService;

    @InjectMocks
    private CurrencyConversionService currencyConversionService;

    @Test
    void convertTransaction_shouldConvertSuccessfully() {

        UUID id = UUID.randomUUID();

        Transaction transaction = new Transaction(
                "Test purchase",
                LocalDate.of(2024,1,10),
                new BigDecimal("100.00")
        );

        when(transactionRepository.findById(id))
                .thenReturn(Optional.of(transaction));

        when(exchangeRateService.getExchangeRate(any(), any()))
                .thenReturn(new BigDecimal("0.85"));

        ConvertedTransactionResponseDto result =
                currencyConversionService.convertTransaction(id, "Euro");

        assertEquals(new BigDecimal("100.00"), result.originalUsd());
        assertEquals(new BigDecimal("0.85"), result.exchangeRate());
        assertEquals(new BigDecimal("85.00"), result.convertedAmount());
    }

    @Test
    void convertTransaction_shouldThrowWhenTransactionNotFound() {

        UUID id = UUID.randomUUID();

        when(transactionRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                TransactionNotFoundException.class,
                () -> currencyConversionService.convertTransaction(id, "Euro")
        );
    }

    @Test
    void convertTransaction_shouldThrowWhenCurrencyNull() {

        UUID id = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> currencyConversionService.convertTransaction(id, null)
        );
    }

    @Test
    void convertTransaction_shouldThrowWhenCurrencyBlank() {

        UUID id = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> currencyConversionService.convertTransaction(id, " ")
        );
    }

    @Test
    void convertTransaction_shouldRoundConvertedAmount() {

        UUID id = UUID.randomUUID();

        Transaction transaction =
                new Transaction(
                        "Test purchase",
                        LocalDate.of(2024,1,10),
                        new BigDecimal("10.00")
                );

        when(transactionRepository.findById(id))
                .thenReturn(Optional.of(transaction));

        when(exchangeRateService.getExchangeRate("Euro", transaction.getTransactionDate()))
                .thenReturn(new BigDecimal("0.8532"));

        ConvertedTransactionResponseDto result =
                currencyConversionService.convertTransaction(id, "Euro");

        assertEquals(new BigDecimal("8.53"), result.convertedAmount());
    }
}