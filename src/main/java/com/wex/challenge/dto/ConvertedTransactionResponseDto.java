package com.wex.challenge.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ConvertedTransactionResponseDto(
        UUID id,
        String description,
        LocalDate transactionDate,
        BigDecimal originalUsd,
        BigDecimal exchangeRate,
        BigDecimal convertedAmount
) {
}
