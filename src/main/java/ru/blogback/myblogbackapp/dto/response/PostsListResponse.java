package ru.blogback.myblogbackapp.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record PostsListResponse(
        List<PostResponse> posts,
        boolean hasPrev,
        boolean hasNext,
        int lastPage
) {}
