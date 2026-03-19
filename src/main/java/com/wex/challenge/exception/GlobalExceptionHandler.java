package com.wex.challenge.exception;

import com.wex.challenge.exception.dto.ErrorResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleTransactionNotFound(TransactionNotFoundException ex) {
        return ResponseEntity.status(404).body(
                new ErrorResponseDto(
                        404,
                        "TRANSACTION_NOT_FOUND",
                        ex.getMessage(),
                        LocalDateTime.now(),
                        null
                )
        );
    }

    @ExceptionHandler(CurrencyConversionException.class)
    public ResponseEntity<ErrorResponseDto> handleCurrencyConversion(CurrencyConversionException ex) {
        return ResponseEntity.status(422).body(
                new ErrorResponseDto(
                        422,
                        "CURRENCY_CONVERSION_ERROR",
                        ex.getMessage(),
                        LocalDateTime.now(),
                        null
                )
        );
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ErrorResponseDto> handleExternalService(ExternalServiceException ex) {
        return ResponseEntity.status(503).body(
                new ErrorResponseDto(
                        503,
                        "EXTERNAL_SERVICE_ERROR",
                        ex.getMessage(),
                        LocalDateTime.now(),
                        null
                )
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {

        Map<String,String> fieldErrors = new HashMap<>();

        ex.getBindingResult().getFieldErrors()
                .forEach(error ->
                        fieldErrors.put(error.getField(), error.getDefaultMessage())
                );

        return ResponseEntity.badRequest().body(
                new ErrorResponseDto(
                        400,
                        "VALIDATION_ERROR",
                        "Validation failed",
                        LocalDateTime.now(),
                        fieldErrors
                )
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> handleBadFormat(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(
                new ErrorResponseDto(
                        400,
                        "INVALID_REQUEST",
                        "Invalid request format. Check JSON and date format (YYYY-MM-DD)",
                        LocalDateTime.now(),
                        null
                )
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(
                new ErrorResponseDto(
                        400,
                        "INVALID_ARGUMENT",
                        ex.getMessage(),
                        LocalDateTime.now(),
                        null
                )
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponseDto> handleMissingParams(MissingServletRequestParameterException ex) {
        return ResponseEntity.badRequest().body(
                new ErrorResponseDto(
                        400,
                        "MISSING_PARAMETER",
                        "Required parameter '" + ex.getParameterName() + "' is missing",
                        LocalDateTime.now(),
                        null
                )
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleUnexpected(Exception ex) {
        return ResponseEntity.internalServerError().body(
                new ErrorResponseDto(
                        500,
                        "INTERNAL_SERVER_ERROR",
                        "Unexpected error occurred",
                        LocalDateTime.now(),
                        null
                )
        );
    }

    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDto> handleTypeMismatch(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException ex) {
        String message = String.format("Invalid value for '%s': '%s'. Expected type: %s",
                ex.getName(), ex.getValue(), ex.getRequiredType().getSimpleName());

        return ResponseEntity.badRequest().body(
                new ErrorResponseDto(
                        400,
                        "INVALID_ARGUMENT_TYPE",
                        message,
                        LocalDateTime.now(),
                        null
                )
        );
    }
}