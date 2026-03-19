# WEX Treasury Financial Dashboard

A Spring Boot application built to solve the **WEX Product Challenge**, providing a complete workflow for managing financial transactions and converting them using official U.S. Treasury exchange rates.

The system supports:

- creation of USD transactions
- currency conversion based on historical rates
- integration with the U.S. Treasury API
- a lightweight dashboard for visualization

---

# Architecture & Tech Stack

## Core Technologies

- Java 21
- Spring Boot 3.2
- Spring Data JPA
- H2 in-memory database
- Spring Cache (Caffeine)
- WebClient (Reactive)
- Thymeleaf
- JUnit 5 + Mockito

---

# Application Overview

The application follows a layered architecture:

controller → HTTP layer  
service → business logic  
integration → external API communication  
repository → persistence  
dto → data transfer  
exception → error handling  
config → infrastructure

---

# Features

## 1. Transaction Management

Create financial transactions with:

- description (max 50 chars)
- transaction date
- USD amount
- - **duplicate prevention** (same description, date, and amount)

### Endpoint

POST /api/v1/transactions

### Example

{
"description": "Amazon purchase",
"transactionDate": "2026-03-13",
"amount": 100.00
}

### Duplicate Transaction Response

{
"status": 400,
"error": "VALIDATION_ERROR",
"message": "Transaction already exists with same description, date and amount",
"timestamp": "2026-03-19T10:00:00",
"fieldErrors": null
}

---

## 2. Currency Conversion

Convert a transaction into another currency using Treasury exchange rates.

### Endpoint

GET /api/v1/transactions/{id}/convert?targetCurrency=Brazil-Real

### Example Response

{
"id": "uuid",
"description": "Amazon purchase",
"transactionDate": "2026-03-13",
"originalUsd": 100.00,
"exchangeRate": 5.12,
"convertedAmount": 512.00
}

---

## 3. Currency Listing

GET /api/v1/currencies

Returns all supported currencies ordered by display name.

---

## 4. Dashboard

GET /

Server-rendered UI displaying transactions.

---

# Exchange Rate Integration

The application integrates with the U.S. Treasury Rates of Exchange API.

Flow:

1. Retrieve transaction from database
2. Query Treasury API using currency and record_date <= transactionDate
3. Sort by most recent (-record_date)
4. Retrieve latest available rate
5. Validate business rules
6. Apply conversion

---

# Business Rule: 6-Month Constraint

A transaction cannot be converted if the exchange rate is older than 6 months relative to the transaction date.

Implementation logic:

If rateData.recordDate is before (transactionDate minus 6 months), the conversion is rejected with a CurrencyConversionException.

---

# Financial Precision

All monetary calculations use:

- BigDecimal
- scale = 2
- RoundingMode.HALF_UP

---

# Caching Strategy

Exchange rates are cached using Caffeine:

- cache name: exchangeRates
- key: currency + "_" + date
- TTL: 12 hours
- max size: 1000

Benefits:

- reduces API calls
- improves performance
- stabilizes repeated conversions

---

# External API Configuration

The application uses a custom WebClient with SSL support.

Behavior:

- If certificates are present → secure connection is used
- If not → fallback to default WebClient

This supports both secure production environments and simple local execution.

---

# Error Handling

Centralized using @RestControllerAdvice.

Handled exceptions:

- TransactionNotFoundException → 404
- CurrencyConversionException → 422
- ExternalServiceException → 503
- MethodArgumentNotValidException → 400
- HttpMessageNotReadableException → 400
- IllegalArgumentException → 400
- MissingServletRequestParameterException → 400
- Exception → 500

Example response:

{
"status": 400,
"error": "MISSING_PARAMETER",
"message": "Required parameter 'targetCurrency' is missing",
"timestamp": "2026-03-18T20:00:00",
"fieldErrors": null
}

---

# Testing Strategy

Tests are implemented using JUnit 5 and Mockito.

Coverage includes:

- transaction creation
- exchange rate retrieval
- conversion logic
- 6-month validation rule
- error scenarios

External API calls are mocked.

---

# Running the Application

Prerequisites:

- Java 21+
- Maven

Build:

mvn clean verify

Run:

mvn spring-boot:run

Access:

http://localhost:8080

---

# Design Principles

- separation of concerns
- DTO-driven API
- strong validation at boundaries
- deterministic financial calculations
- external integration isolation
- centralized error handling

---

# Possible Improvements

- replace H2 with PostgreSQL
- add authentication/authorization
- observability (metrics, tracing)
- rate limiting for external API
- Docker support
- resilience patterns (retry/circuit breaker)

---

# Summary

This project provides a clean implementation of the WEX challenge with:

- correct use of historical exchange rates
- strict financial precision
- proper error handling
- external API integration
- caching for performance
- enforcement of the 6-month business rule  