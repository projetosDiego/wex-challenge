package com.wex.challenge.controller;

import com.wex.challenge.dto.CurrencyResponseDto;
import com.wex.challenge.service.CurrencyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(CurrencyController.class)
class CurrencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CurrencyService currencyService;

    @Test
    void getCurrencies_shouldReturnCurrencies() throws Exception {

        List<CurrencyResponseDto> currencies = List.of(
                new CurrencyResponseDto("EURO", "Euro"),
                new CurrencyResponseDto("CANADA-DOLLAR", "Canadian Dollar")
        );

        when(currencyService.getAllCurrencies()).thenReturn(currencies);

        mockMvc.perform(get("/api/v1/currencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].code").value("EURO"))
                .andExpect(jsonPath("$[0].name").value("Euro"))
                .andExpect(jsonPath("$[1].code").value("CANADA-DOLLAR"))
                .andExpect(jsonPath("$[1].name").value("Canadian Dollar"));

        verify(currencyService).getAllCurrencies();
    }
}