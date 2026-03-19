package com.wex.challenge.service;

import com.wex.challenge.domain.Currency;
import com.wex.challenge.dto.CurrencyResponseDto;
import com.wex.challenge.repository.CurrencyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CurrencyServiceTest {

    @Mock
    private CurrencyRepository currencyRepository;

    @InjectMocks
    private CurrencyService currencyService;

    @Test
    void getAllCurrencies_shouldReturnMappedCurrencies() {

        Currency euro = new Currency("EURO", "Euro");
        Currency cad = new Currency("CANADA-DOLLAR", "Canadian Dollar");

        when(currencyRepository.findAllByOrderByDisplayNameAsc())
                .thenReturn(List.of(euro, cad));

        List<CurrencyResponseDto> result = currencyService.getAllCurrencies();

        assertEquals(2, result.size());

        assertEquals("EURO", result.get(0).code());
        assertEquals("Euro", result.get(0).name());

        assertEquals("CANADA-DOLLAR", result.get(1).code());
        assertEquals("Canadian Dollar", result.get(1).name());

        verify(currencyRepository).findAllByOrderByDisplayNameAsc();
    }

    @Test
    void getAllCurrencies_shouldReturnEmptyList() {

        when(currencyRepository.findAllByOrderByDisplayNameAsc())
                .thenReturn(List.of());

        List<CurrencyResponseDto> result = currencyService.getAllCurrencies();

        assertTrue(result.isEmpty());

        verify(currencyRepository).findAllByOrderByDisplayNameAsc();
    }
}