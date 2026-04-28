package ru.blogback.myblogbackapp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.blogback.myblogbackapp.dao.CommentDao;
import ru.blogback.myblogbackapp.dao.PostDao;
import ru.blogback.myblogbackapp.dto.request.CommentRequest;
import ru.blogback.myblogbackapp.dto.request.UpdateCommentRequest;
import ru.blogback.myblogbackapp.dto.response.CommentResponse;
import ru.blogback.myblogbackapp.exception.ResourceNotFoundException;
import ru.blogback.myblogbackapp.exception.ValidationException;
import ru.blogback.myblogbackapp.mapper.CommentMapper;
import ru.blogback.myblogbackapp.model.Comment;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class CommentServiceImpl implements CommentService {


    private final CommentDao commentDao;
    private final PostDao postDao;
    private final CommentMapper commentMapper;

    @Override
    @Transactional
    public CommentResponse createComment(Long postId, CommentRequest request) {
        log.info("Creating new comment for post id: {}", postId);

        if (!postDao.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        if (!request.postId().equals(postId)) {
            throw new ValidationException("Post ID in URL does not match Post ID in request body");
        }

        Comment comment = commentMapper.toModel(request);
        Comment savedComment = commentDao.save(comment);

        postDao.updateCommentsCount(postId, 1);

        log.info("Comment created successfully with id: {} for post id: {}", savedComment.getId(), postId);
        return commentMapper.toResponse(savedComment);
    }

    @Override
    public List<CommentResponse> getCommentsByPostId(Long postId) {
        log.info("Fetching comments for post id: {}", postId);

        if (!postDao.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        List<Comment> comments = commentDao.findByPostId(postId);

        return commentMapper.toResponseList(comments);
    }

    @Override
    public CommentResponse getCommentById(Long postId, Long commentId) {
        log.info("Fetching comment id: {} for post id: {}", commentId, postId);

        if (!postDao.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        if (!commentDao.belongsToPost(commentId, postId)) {
            throw new ResourceNotFoundException("Comment not found with id: " + commentId + " for post id: " + postId);
        }

        Comment comment = commentDao.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        return commentMapper.toResponse(comment);
    }

    @Override
    @Transactional
    public CommentResponse updateComment(Long postId, Long commentId, UpdateCommentRequest request) {
        log.info("Updating comment id: {} for post id: {}", commentId, postId);

        if (!postDao.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        if (!commentDao.belongsToPost(commentId, postId)) {
            throw new ResourceNotFoundException("Comment not found with id: " + commentId + " for post id: " + postId);
        }

        if (!request.id().equals(commentId)) {
            throw new ValidationException("Comment ID in URL does not match ID in request body");
        }

        if (!request.postId().equals(postId)) {
            throw new ValidationException("Post ID in URL does not match Post ID in request body");
        }

        Comment comment = commentDao.findById(commentId).get();
        commentMapper.updateModel(request, comment);

        int updated = commentDao.update(comment);

        if (updated == 0) {
            throw new RuntimeException("Failed to update comment with id: " + commentId);
        }

        Comment updatedComment = commentDao.findById(commentId).get();

        log.info("Comment updated successfully with id: {}", commentId);
        return commentMapper.toResponse(updatedComment);
    }

    @Override
    @Transactional
    public void deleteComment(Long postId, Long commentId) {
        log.info("Deleting comment id: {} for post id: {}", commentId, postId);

        if (!postDao.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        if (!commentDao.belongsToPost(commentId, postId)) {
            throw new ResourceNotFoundException("Comment not found with id: " + commentId + " for post id: " + postId);
        }

        int deleted = commentDao.deleteById(commentId);

        if (deleted == 0) {
            throw new RuntimeException("Failed to delete comment with id: " + commentId);
        }

        postDao.updateCommentsCount(postId, -1);

        log.info("Comment deleted successfully with id: {}", commentId);
    }
}
