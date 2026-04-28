package ru.blogback.myblogbackapp.dto.response;

import lombok.Builder;

import java.util.Map;

@Builder
public record ErrorResponse(
        String message,
        int status,
        String error,
        Map<String, String> validationErrors
) {}
