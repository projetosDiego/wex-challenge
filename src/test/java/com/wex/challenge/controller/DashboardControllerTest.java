package com.wex.challenge.controller;

import com.wex.challenge.dto.TransactionViewDto;
import com.wex.challenge.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Test
    void dashboard_shouldReturnDashboardViewWithTransactions() throws Exception {

        List<TransactionViewDto> transactions = List.of(
                new TransactionViewDto(
                        UUID.randomUUID(),
                        "Test purchase",
                        LocalDate.of(2024,1,10),
                        new BigDecimal("100.00")
                )
        );

        when(transactionService.getDashboardTransactions()).thenReturn(transactions);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("transactions"))
                .andExpect(model().attribute("transactions", transactions));

        verify(transactionService).getDashboardTransactions();
    }

    @Test
    void dashboard_shouldReturnEmptyTransactionsList() throws Exception {

        when(transactionService.getDashboardTransactions()).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("transactions"))
                .andExpect(model().attribute("transactions", List.of()));

        verify(transactionService).getDashboardTransactions();
    }
}