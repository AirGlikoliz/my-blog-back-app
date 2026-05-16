package ru.blogback.myblogbackapp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import ru.blogback.myblogbackapp.dao.CommentDao;
import ru.blogback.myblogbackapp.dao.PostDao;
import ru.blogback.myblogbackapp.dto.request.CommentRequest;
import ru.blogback.myblogbackapp.dto.request.UpdateCommentRequest;
import ru.blogback.myblogbackapp.dto.response.CommentResponse;
import ru.blogback.myblogbackapp.exception.ResourceNotFoundException;
import ru.blogback.myblogbackapp.mapper.CommentMapper;
import ru.blogback.myblogbackapp.model.Comment;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = CommentServiceImpl.class)
class CommentServiceImplTest {

    @MockBean
    private CommentDao commentDao;

    @MockBean
    private PostDao postDao;

    @MockBean
    private CommentMapper commentMapper;

    @Autowired
    private CommentServiceImpl commentService;

    private Comment comment;
    private CommentRequest commentRequest;
    private CommentResponse commentResponse;
    private UpdateCommentRequest updateRequest;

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
        when(postDao.existsById(1L)).thenReturn(true);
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
    void deleteComment_Success() {
        // given
        when(postDao.existsById(1L)).thenReturn(true);
        when(commentDao.belongsToPost(1L, 1L)).thenReturn(true);
        when(commentDao.deleteById(1L)).thenReturn(1);
        when(postDao.updateCommentsCount(1L, -1)).thenReturn(1);

        // when
        commentService.deleteComment(1L, 1L);

        // then
        verify(commentDao, times(1)).deleteById(1L);
        verify(postDao, times(1)).updateCommentsCount(1L, -1);
    }
}