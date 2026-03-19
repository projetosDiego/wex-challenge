    package com.wex.challenge.controller;

    import com.wex.challenge.dto.ConvertedTransactionResponseDto;
    import com.wex.challenge.dto.TransactionRequestDto;
    import com.wex.challenge.dto.TransactionResponseDto;
    import com.wex.challenge.service.CurrencyConversionService;
    import com.wex.challenge.service.TransactionService;
    import jakarta.validation.Valid;
    import org.springframework.http.HttpStatus;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PathVariable;
    import org.springframework.web.bind.annotation.PostMapping;
    import org.springframework.web.bind.annotation.RequestBody;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RequestParam;
    import org.springframework.web.bind.annotation.ResponseStatus;
    import org.springframework.web.bind.annotation.RestController;

    import java.util.UUID;

    @RestController
    @RequestMapping("/api/v1/transactions")
    public class TransactionController {

        private final TransactionService transactionService;
        private final CurrencyConversionService currencyConversionService;

        public TransactionController(TransactionService transactionService, CurrencyConversionService currencyConversionService) {
            this.transactionService = transactionService;
            this.currencyConversionService = currencyConversionService;
        }

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public TransactionResponseDto createTransaction(@Valid @RequestBody TransactionRequestDto request) {
            return transactionService.createTransaction(request);
        }

        @GetMapping("/{id}/convert")
        public ConvertedTransactionResponseDto convertTransaction(
                @PathVariable UUID id,
                @RequestParam String targetCurrency) {
            return currencyConversionService.convertTransaction(id, targetCurrency);
        }
    }
