package com.wex.challenge.service;

import com.wex.challenge.domain.Transaction;
import com.wex.challenge.dto.TransactionRequestDto;
import com.wex.challenge.dto.TransactionResponseDto;
import com.wex.challenge.dto.TransactionViewDto;
import com.wex.challenge.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void createTransaction_shouldCreateTransactionSuccessfully() throws Exception {
        TransactionRequestDto request = new TransactionRequestDto(
                "Test purchase",
                LocalDate.of(2024,1,10),
                new BigDecimal("100.00")
        );

        UUID id = UUID.randomUUID();

        when(transactionRepository.existsByDescriptionAndTransactionDateAndAmount(
                request.description(),
                request.transactionDate(),
                request.amount().setScale(2, BigDecimal.ROUND_HALF_UP)
        )).thenReturn(false);

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> {
                    Transaction t = invocation.getArgument(0);
                    java.lang.reflect.Field field = Transaction.class.getDeclaredField("id");
                    field.setAccessible(true);
                    field.set(t, id);
                    return t;
                });

        TransactionResponseDto result = transactionService.createTransaction(request);

        assertEquals("Test purchase", result.description());
        assertEquals(new BigDecimal("100.00"), result.amount());
        assertEquals(LocalDate.of(2024,1,10), result.transactionDate());
        assertEquals(id, result.id());

        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void createTransaction_shouldRoundAmount() {
        TransactionRequestDto request = new TransactionRequestDto(
                "Test purchase",
                LocalDate.of(2024,1,10),
                new BigDecimal("100.567")
        );

        when(transactionRepository.existsByDescriptionAndTransactionDateAndAmount(
                request.description(),
                request.transactionDate(),
                request.amount().setScale(2, BigDecimal.ROUND_HALF_UP)
        )).thenReturn(false);

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDto result = transactionService.createTransaction(request);

        assertEquals(new BigDecimal("100.57"), result.amount());
    }

    @Test
    void createTransaction_shouldThrowExceptionIfDuplicate() {
        TransactionRequestDto request = new TransactionRequestDto(
                "Duplicate purchase",
                LocalDate.of(2024,1,10),
                new BigDecimal("50.00")
        );

        when(transactionRepository.existsByDescriptionAndTransactionDateAndAmount(
                request.description(),
                request.transactionDate(),
                request.amount().setScale(2, BigDecimal.ROUND_HALF_UP)
        )).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> transactionService.createTransaction(request));

        assertEquals("Transaction already exists with same description, date and amount", ex.getMessage());

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void getDashboardTransactions_shouldReturnMappedTransactions() {
        Transaction t1 = new Transaction(
                "Purchase 1",
                LocalDate.of(2024,1,10),
                new BigDecimal("20.00")
        );

        Transaction t2 = new Transaction(
                "Purchase 2",
                LocalDate.of(2024,1,9),
                new BigDecimal("30.00")
        );

        when(transactionRepository.findAllByOrderByTransactionDateDesc())
                .thenReturn(List.of(t1, t2));

        List<TransactionViewDto> result = transactionService.getDashboardTransactions();

        assertEquals(2, result.size());
        assertEquals("Purchase 1", result.get(0).description());
        assertEquals("Purchase 2", result.get(1).description());

        verify(transactionRepository).findAllByOrderByTransactionDateDesc();
    }

    @Test
    void getDashboardTransactions_shouldReturnEmptyList() {
        when(transactionRepository.findAllByOrderByTransactionDateDesc())
                .thenReturn(List.of());

        List<TransactionViewDto> result = transactionService.getDashboardTransactions();

        assertTrue(result.isEmpty());

        verify(transactionRepository).findAllByOrderByTransactionDateDesc();
    }
}