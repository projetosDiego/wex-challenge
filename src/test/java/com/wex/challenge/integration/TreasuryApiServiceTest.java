package com.wex.challenge.integration;

import com.wex.challenge.integration.dto.TreasuryApiResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TreasuryApiServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec<?> uriSpec;

    @Mock
    private WebClient.RequestHeadersSpec<?> headersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    private TreasuryApiService treasuryApiService;

    @BeforeEach
    void setup() {
        treasuryApiService = new TreasuryApiService(webClient);
    }

    @Test
    void getLatestExchangeRate_shouldReturnRate() {

        String currency = "Euro";
        LocalDate date = LocalDate.of(2024,1,10);

        TreasuryApiResponseDto.RateData rate =
                new TreasuryApiResponseDto.RateData(
                        date,
                        new BigDecimal("0.85")
                );

        TreasuryApiResponseDto response =
                new TreasuryApiResponseDto(List.of(rate));

        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) uriSpec);

        when(uriSpec.uri(any(Function.class))).thenReturn(headersSpec);

        when(headersSpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.bodyToMono(TreasuryApiResponseDto.class))
                .thenReturn(Mono.just(response));

        Optional<TreasuryApiResponseDto.RateData> result =
                treasuryApiService.getLatestExchangeRate(currency, date);

        assertTrue(result.isPresent());
    }
}