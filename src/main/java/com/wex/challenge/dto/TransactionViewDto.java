package com.wex.challenge.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionViewDto(
        UUID id,
        String description,
        LocalDate transactionDate,
        BigDecimal amount
) {}
