package com.wex.challenge.service;

import com.wex.challenge.exception.CurrencyConversionException;
import com.wex.challenge.integration.TreasuryApiService;
import com.wex.challenge.integration.dto.TreasuryApiResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class ExchangeRateService {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateService.class);

    private final TreasuryApiService treasuryApiService;

    public ExchangeRateService(TreasuryApiService treasuryApiService) {
        this.treasuryApiService = treasuryApiService;
    }

    @Cacheable(
            value = "exchangeRates",
            key = "#currency + '_' + #date"
    )
    public BigDecimal getExchangeRate(String currency, LocalDate date) {
        log.info("Fetching exchange rate from Treasury API for {} at {}", currency, date);

        TreasuryApiResponseDto.RateData rateData =
                treasuryApiService
                        .getLatestExchangeRate(currency, date)
                        .orElseThrow(() ->
                                new CurrencyConversionException("Purchase cannot be converted"));

        if (rateData.recordDate().isBefore(date.minusMonths(6))) {
            throw new CurrencyConversionException(
                    "Exchange rate older than 6 months cannot be used for conversion"
            );
        }

        return rateData.exchangeRate();
    }
}