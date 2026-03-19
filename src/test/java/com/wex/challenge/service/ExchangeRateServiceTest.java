package com.wex.challenge.service;

import com.wex.challenge.exception.CurrencyConversionException;
import com.wex.challenge.integration.TreasuryApiService;
import com.wex.challenge.integration.dto.TreasuryApiResponseDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

    @Mock
    private TreasuryApiService treasuryApiService;

    @InjectMocks
    private ExchangeRateService exchangeRateService;

    @Test
    void getExchangeRate_shouldReturnExchangeRate() {

        String currency = "Euro";
        LocalDate date = LocalDate.of(2024, 1, 10);

        LocalDate rateDate = date.minusMonths(2);

        TreasuryApiResponseDto.RateData rateData =
                new TreasuryApiResponseDto.RateData(
                        rateDate,
                        new BigDecimal("0.85")
                );

        when(treasuryApiService.getLatestExchangeRate(currency, date))
                .thenReturn(Optional.of(rateData));

        BigDecimal result = exchangeRateService.getExchangeRate(currency, date);

        assertEquals(new BigDecimal("0.85"), result);

        verify(treasuryApiService).getLatestExchangeRate(currency, date);
    }

    @Test
    void getExchangeRate_shouldThrowExceptionWhenRateNotFound() {

        String currency = "Euro";
        LocalDate date = LocalDate.of(2024, 1, 10);

        when(treasuryApiService.getLatestExchangeRate(currency, date))
                .thenReturn(Optional.empty());

        CurrencyConversionException ex = assertThrows(
                CurrencyConversionException.class,
                () -> exchangeRateService.getExchangeRate(currency, date)
        );

        assertEquals("Purchase cannot be converted", ex.getMessage());

        verify(treasuryApiService).getLatestExchangeRate(currency, date);
    }

    @Test
    void getExchangeRate_shouldThrowExceptionWhenRateOlderThanSixMonths() {

        String currency = "Euro";
        LocalDate date = LocalDate.of(2024, 7, 10);

        LocalDate oldRateDate = date.minusMonths(7);

        TreasuryApiResponseDto.RateData rateData =
                new TreasuryApiResponseDto.RateData(
                        oldRateDate,
                        new BigDecimal("0.85")
                );

        when(treasuryApiService.getLatestExchangeRate(currency, date))
                .thenReturn(Optional.of(rateData));

        CurrencyConversionException ex = assertThrows(
                CurrencyConversionException.class,
                () -> exchangeRateService.getExchangeRate(currency, date)
        );

        assertEquals(
                "Exchange rate older than 6 months cannot be used for conversion",
                ex.getMessage()
        );

        verify(treasuryApiService).getLatestExchangeRate(currency, date);
    }
}