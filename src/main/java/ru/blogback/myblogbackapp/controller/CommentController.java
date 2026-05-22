package ru.blogback.myblogbackapp.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.blogback.myblogbackapp.dto.request.CommentRequest;
import ru.blogback.myblogbackapp.dto.request.UpdateCommentRequest;
import ru.blogback.myblogbackapp.dto.response.CommentResponse;
import ru.blogback.myblogbackapp.service.CommentService;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
@Slf4j
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getCommentsByPostId(@PathVariable("postId") String postIdStr) {
        //Фикс бага фронта, пришлось обработать строку "undefined" вместо чисел
        Long postId;
        try {
            postId = Long.parseLong(postIdStr);
            if (postId <= 0) {
                return ResponseEntity.ok(List.of());
            }
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(List.of());
        }
        log.info("GET /api/posts/{}/comments - fetching all comments", postId);

        if (postId == null || postId <= 0) {
            log.warn("Invalid postId: {} - returning 204 No Content", postId);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        List<CommentResponse> comments = commentService.getCommentsByPostId(postId);
        return ResponseEntity.ok(comments);
    }

    @GetMapping("/{commentId}")
    public ResponseEntity<CommentResponse> getCommentById(@PathVariable("postId") Long postId, @PathVariable("commentId") Long commentId) {
        log.info("GET /api/posts/{}/comments/{} - fetching comment", postId, commentId);

        CommentResponse comment = commentService.getCommentById(postId, commentId);
        return ResponseEntity.ok(comment);
    }

    @PostMapping
    public ResponseEntity<CommentResponse> createComment(@PathVariable("postId") Long postId, @Valid @RequestBody CommentRequest request) {
        log.info("POST /api/posts/{}/comments - creating new comment", postId);

        CommentResponse response = commentService.createComment(postId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(@PathVariable("postId") Long postId, @PathVariable("commentId") Long commentId,
            @Valid @RequestBody UpdateCommentRequest request) {
        log.info("PUT /api/posts/{}/comments/{} - updating comment", postId, commentId);

        if (!request.id().equals(commentId) || !request.postId().equals(postId)) {
            return ResponseEntity.badRequest().build();
        }

        CommentResponse response = commentService.updateComment(postId, commentId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable("postId") Long postId, @PathVariable("commentId") Long commentId) {
        log.info("DELETE /api/posts/{}/comments/{} - deleting comment", postId, commentId);

        commentService.deleteComment(postId, commentId);
        return ResponseEntity.ok().build();
    }
}
