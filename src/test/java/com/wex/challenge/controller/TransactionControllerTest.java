package com.wex.challenge.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wex.challenge.dto.ConvertedTransactionResponseDto;
import com.wex.challenge.dto.TransactionRequestDto;
import com.wex.challenge.dto.TransactionResponseDto;
import com.wex.challenge.service.CurrencyConversionService;
import com.wex.challenge.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @MockBean
    private CurrencyConversionService currencyConversionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createTransaction_shouldReturnCreatedTransaction() throws Exception {

        TransactionRequestDto request = new TransactionRequestDto(
                "Test purchase",
                LocalDate.of(2024,1,10),
                new BigDecimal("100.00")
        );

        UUID id = UUID.randomUUID();

        TransactionResponseDto response = new TransactionResponseDto(
                id,
                "Test purchase",
                LocalDate.of(2024,1,10),
                new BigDecimal("100.00")
        );

        when(transactionService.createTransaction(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.description").value("Test purchase"))
                .andExpect(jsonPath("$.amount").value(100.00));

        verify(transactionService).createTransaction(any());
    }

    @Test
    void createTransaction_shouldFailWhenDescriptionTooLong() throws Exception {

        TransactionRequestDto request = new TransactionRequestDto(
                "This description is intentionally longer than fifty characters to trigger validation",
                LocalDate.of(2024,1,10),
                new BigDecimal("100.00")
        );

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void convertTransaction_shouldReturnConvertedTransaction() throws Exception {

        UUID id = UUID.randomUUID();

        ConvertedTransactionResponseDto response =
                new ConvertedTransactionResponseDto(
                        id,
                        "Test purchase",
                        LocalDate.of(2024,1,10),
                        new BigDecimal("100.00"),
                        new BigDecimal("0.85"),
                        new BigDecimal("85.00")
                );

        when(currencyConversionService.convertTransaction(id, "Euro"))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/transactions/{id}/convert", id)
                        .param("targetCurrency", "Euro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.exchangeRate").value(0.85))
                .andExpect(jsonPath("$.convertedAmount").value(85.00));

        verify(currencyConversionService)
                .convertTransaction(id, "Euro");
    }

    @Test
    void convertTransaction_shouldFailWhenCurrencyMissing() throws Exception {

        UUID id = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/transactions/{id}/convert", id))
                .andExpect(status().isBadRequest());
    }
}