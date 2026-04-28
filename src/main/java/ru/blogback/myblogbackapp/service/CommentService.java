package ru.blogback.myblogbackapp.service;

import ru.blogback.myblogbackapp.dto.request.CommentRequest;
import ru.blogback.myblogbackapp.dto.request.UpdateCommentRequest;
import ru.blogback.myblogbackapp.dto.response.CommentResponse;

import java.util.List;

public interface CommentService {

    CommentResponse createComment(Long postId, CommentRequest request);

    List<CommentResponse> getCommentsByPostId(Long postId);

    CommentResponse getCommentById(Long postId, Long commentId);

    CommentResponse updateComment(Long postId, Long commentId, UpdateCommentRequest request);

    void deleteComment(Long postId, Long commentId);
}
