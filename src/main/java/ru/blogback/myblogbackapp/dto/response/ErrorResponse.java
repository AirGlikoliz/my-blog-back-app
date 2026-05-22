package ru.blogback.myblogbackapp.dto.response;

import lombok.Builder;

@Builder
public record ErrorResponse(
        String message,
        int status,
        String error
) {}
