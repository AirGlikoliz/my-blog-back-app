package ru.blogback.myblogbackapp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.blogback.myblogbackapp.dao.CommentDao;
import ru.blogback.myblogbackapp.dao.PostDao;
import ru.blogback.myblogbackapp.dto.request.CommentRequest;
import ru.blogback.myblogbackapp.dto.request.UpdateCommentRequest;
import ru.blogback.myblogbackapp.dto.response.CommentResponse;
import ru.blogback.myblogbackapp.exception.ResourceNotFoundException;
import ru.blogback.myblogbackapp.mapper.CommentMapper;
import ru.blogback.myblogbackapp.model.Comment;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentDao commentDao;

    @Mock
    private PostDao postDao;

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    private Comment comment;
    private CommentRequest commentRequest;
    private CommentResponse commentResponse;
    private UpdateCommentRequest updateRequest;
    private CommentResponse updateCommentResponse;

    @BeforeEach
    void setUp() {
        comment = Comment.builder()
                .id(1L)
                .text("Test comment")
                .postId(1L)
                .build();

        commentRequest = CommentRequest.builder()
                .text("Test comment")
                .postId(1L)
                .build();

        commentResponse = CommentResponse.builder()
                .id(1L)
                .text("Test comment")
                .postId(1L)
                .build();

        updateCommentResponse = CommentResponse.builder()
                .id(1L)
                .text("Updated comment")
                .postId(1L)
                .build();

        updateRequest = UpdateCommentRequest.builder()
                .id(1L)
                .text("Updated comment")
                .postId(1L)
                .build();
    }

    @Test
    void createComment_Success() {
        // given
        when(postDao.existsById(1L)).thenReturn(true);
        when(commentMapper.toModel(commentRequest)).thenReturn(comment);
        when(commentDao.save(any(Comment.class))).thenReturn(comment);
        when(commentMapper.toResponse(comment)).thenReturn(commentResponse);
        when(postDao.updateCommentsCount(1L, 1)).thenReturn(1);

        // when
        CommentResponse result = commentService.createComment(1L, commentRequest);

        // then
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test comment", result.text());

        verify(commentDao, times(1)).save(any(Comment.class));
        verify(postDao, times(1)).updateCommentsCount(1L, 1);
    }

    @Test
    void createComment_PostNotFound_ThrowsException() {
        // given
        when(postDao.existsById(999L)).thenReturn(false);

        // when & then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> commentService.createComment(999L, commentRequest));

        assertEquals("Post not found with id: 999", exception.getMessage());

        verify(commentDao, never()).save(any(Comment.class));
    }

    @Test
    void getCommentsByPostId_Success() {
        // given
        when(commentDao.findByPostId(1L)).thenReturn(List.of(comment));
        when(commentMapper.toResponseList(anyList())).thenReturn(List.of(commentResponse));

        // when
        List<CommentResponse> result = commentService.getCommentsByPostId(1L);

        // then
        assertNotNull(result);
        assertEquals(1, result.size());

        verify(commentDao, times(1)).findByPostId(1L);
    }

    @Test
    void updateComment_Success() {
        // given
        Long postId = 1L;
        Long commentId = 1L;

        when(commentDao.findById(commentId)).thenReturn(Optional.of(comment));
        doNothing().when(commentMapper).updateModel(updateRequest, comment);
        when(commentDao.update(comment)).thenReturn(1);
        when(commentMapper.toResponse(comment)).thenReturn(updateCommentResponse);

        // when
        CommentResponse result = commentService.updateComment(postId, commentId, updateRequest);

        // then
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Updated comment", result.text());

        verify(commentDao, times(1)).findById(commentId);
        verify(commentMapper, times(1)).updateModel(updateRequest, comment);
        verify(commentDao, times(1)).update(comment);
        verify(commentMapper, times(1)).toResponse(comment);
    }

    @Test
    void updateComment_CommentNotFound_ThrowsException() {
        // given
        Long postId = 1L;
        Long commentId = 999L;

        when(commentDao.findById(commentId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(ResourceNotFoundException.class,
                () -> commentService.updateComment(postId, commentId, updateRequest));

        verify(commentDao, times(1)).findById(commentId);
        verify(commentDao, never()).update(any());
        verify(commentMapper, never()).updateModel(any(), any());
    }

    @Test
    void updateComment_CommentDoesNotBelongToPost_ThrowsException() {
        // given
        Long postId = 1L;
        Long commentId = 1L;

        Comment commentFromOtherPost = Comment.builder()
                .id(1L)
                .text("Original comment")
                .postId(2L)
                .build();

        when(commentDao.findById(commentId)).thenReturn(Optional.of(commentFromOtherPost));

        // when & then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> commentService.updateComment(postId, commentId, updateRequest));

        assertEquals("Comment not found with id: 1 for post id: 1", exception.getMessage());

        verify(commentDao, times(1)).findById(commentId);
        verify(commentDao, never()).update(any());
    }

    @Test
    void updateComment_UpdateFails_ReturnsZero_ThrowsException() {
        // given
        Long postId = 1L;
        Long commentId = 1L;

        when(commentDao.findById(commentId)).thenReturn(Optional.of(comment));
        doNothing().when(commentMapper).updateModel(updateRequest, comment);
        when(commentDao.update(comment)).thenReturn(0);

        // when & then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> commentService.updateComment(postId, commentId, updateRequest));

        assertEquals("Failed to update comment with id: 1", exception.getMessage());

        verify(commentDao, times(1)).findById(commentId);
        verify(commentDao, times(1)).update(comment);
    }

    @Test
    void deleteComment_Success() {
        Long postId = 1L;
        Long commentId = 1L;

        when(commentDao.findById(commentId)).thenReturn(Optional.of(comment));
        when(commentDao.deleteById(commentId)).thenReturn(1);
        when(postDao.updateCommentsCount(postId, -1)).thenReturn(1);

        // when
        commentService.deleteComment(postId, commentId);

        // then
        verify(commentDao, times(1)).findById(commentId);
        verify(commentDao, times(1)).deleteById(commentId);
        verify(postDao, times(1)).updateCommentsCount(postId, -1);
    }

    @Test
    void deleteComment_CommentNotFound_ThrowsException() {
        // given
        Long postId = 1L;
        Long commentId = 999L;

        when(commentDao.findById(commentId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(ResourceNotFoundException.class,
                () -> commentService.deleteComment(postId, commentId));

        verify(commentDao, times(1)).findById(commentId);
        verify(commentDao, never()).deleteById(anyLong());
        verify(postDao, never()).updateCommentsCount(anyLong(), anyInt());
    }

    @Test
    void deleteComment_CommentDoesNotBelongToPost_ThrowsException() {
        // given
        Long postId = 1L;
        Long commentId = 1L;

        Comment commentFromOtherPost = Comment.builder()
                .id(1L)
                .text("Original comment")
                .postId(2L)
                .build();

        when(commentDao.findById(commentId)).thenReturn(Optional.of(commentFromOtherPost));

        // when & then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> commentService.deleteComment(postId, commentId));

        assertEquals("Comment not found with id: 1 for post id: 1", exception.getMessage());

        verify(commentDao, times(1)).findById(commentId);
        verify(commentDao, never()).deleteById(anyLong());
        verify(postDao, never()).updateCommentsCount(anyLong(), anyInt());
    }

    @Test
    void deleteComment_DeleteFails_ReturnsZero_ThrowsException() {
        // given
        Long postId = 1L;
        Long commentId = 1L;

        when(commentDao.findById(commentId)).thenReturn(Optional.of(comment));
        when(commentDao.deleteById(commentId)).thenReturn(0);

        // when & then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> commentService.deleteComment(postId, commentId));

        assertEquals("Failed to delete comment with id: 1", exception.getMessage());

        verify(commentDao, times(1)).findById(commentId);
        verify(commentDao, times(1)).deleteById(commentId);
        verify(postDao, never()).updateCommentsCount(anyLong(), anyInt());
    }
}