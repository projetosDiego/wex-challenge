package com.wex.challenge.controller;

import com.wex.challenge.dto.TransactionViewDto;
import com.wex.challenge.service.TransactionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final TransactionService transactionService;

    public DashboardController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        List<TransactionViewDto> transactions = transactionService.getDashboardTransactions();
        model.addAttribute("transactions", transactions);
        return "dashboard";
    }
}
