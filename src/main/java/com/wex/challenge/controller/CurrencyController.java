package com.wex.challenge.controller;

import com.wex.challenge.dto.CurrencyResponseDto;
import com.wex.challenge.service.CurrencyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/currencies")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping
    public List<CurrencyResponseDto> getCurrencies() {
        return currencyService.getAllCurrencies();
    }
}
