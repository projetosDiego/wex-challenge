package com.wex.challenge.exception.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponseDto(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        Map<String,String> fieldErrors
) {}