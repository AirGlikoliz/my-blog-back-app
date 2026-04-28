package ru.blogback.myblogbackapp.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record CommentRequest(
        @NotBlank(message = "Comment text is required")
        String text,

        @NotNull(message = "Post ID is required")
        Long postId
) {}
