package com.wex.challenge.service;

import com.wex.challenge.dto.CurrencyResponseDto;
import com.wex.challenge.repository.CurrencyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CurrencyService {

    private final CurrencyRepository currencyRepository;

    public CurrencyService(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    public List<CurrencyResponseDto> getAllCurrencies() {
        return currencyRepository.findAllByOrderByDisplayNameAsc()
                .stream()
                .map(c -> new CurrencyResponseDto(
                        c.getCountryCurrencyDesc(),
                        c.getDisplayName()))
                .toList();
    }
}
