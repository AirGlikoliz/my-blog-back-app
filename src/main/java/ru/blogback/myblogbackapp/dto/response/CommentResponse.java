package ru.blogback.myblogbackapp.dto.response;

import lombok.Builder;

@Builder
public record CommentResponse(
        Long id,
        String text,
        Long postId
) {}
