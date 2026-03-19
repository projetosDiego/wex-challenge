package com.wex.challenge.integration;

import com.wex.challenge.exception.ExternalServiceException;
import com.wex.challenge.integration.dto.TreasuryApiResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TreasuryApiService {

    private final WebClient treasuryWebClient;

    public TreasuryApiService(WebClient treasuryWebClient) {
        this.treasuryWebClient = treasuryWebClient;
    }

    public Optional<TreasuryApiResponseDto.RateData> getLatestExchangeRate(
            String targetCurrency,
            LocalDate transactionDate
    ) {
        try {
            String filterQuery = String.format(
                    "country_currency_desc:eq:%s,record_date:lte:%s",
                    targetCurrency,
                    transactionDate
            );

            TreasuryApiResponseDto response = treasuryWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("filter", filterQuery)
                            .queryParam("sort", "-record_date")
                            .queryParam("page[size]", 1)
                            .build())
                    .retrieve()
                    .bodyToMono(TreasuryApiResponseDto.class)
                    .block();

            return Optional.ofNullable(response)
                    .map(TreasuryApiResponseDto::data)
                    .filter(data -> !data.isEmpty())
                    .map(List::getFirst);

        } catch (WebClientResponseException ex) {
            throw new ExternalServiceException("Treasury API returned an error: " + ex.getStatusCode());
        } catch (Exception ex) {
            throw new ExternalServiceException("Unable to retrieve exchange rates from Treasury API");
        }
    }
}