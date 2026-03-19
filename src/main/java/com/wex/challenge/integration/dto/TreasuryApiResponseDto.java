package com.wex.challenge.integration.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TreasuryApiResponseDto(
        List<RateData> data
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RateData(
            @JsonProperty("record_date") LocalDate recordDate,
            @JsonProperty("exchange_rate") BigDecimal exchangeRate
    ) {}
}