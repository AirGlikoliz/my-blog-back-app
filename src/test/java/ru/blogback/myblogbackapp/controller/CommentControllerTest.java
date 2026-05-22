package ru.blogback.myblogbackapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.blogback.myblogbackapp.dto.request.CommentRequest;
import ru.blogback.myblogbackapp.dto.request.UpdateCommentRequest;
import ru.blogback.myblogbackapp.dto.response.CommentResponse;
import ru.blogback.myblogbackapp.service.CommentService;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommentController.class)
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CommentService commentService;

    private CommentResponse commentResponse;

    @BeforeEach
    void setUp() {
        commentResponse = CommentResponse.builder()
                .id(1L)
                .text("Test comment")
                .postId(1L)
                .build();
    }

    @Test
    void getCommentsByPostId_Success() throws Exception {
        // given
        when(commentService.getCommentsByPostId(1L)).thenReturn(List.of(commentResponse));

        // when & then
        mockMvc.perform(get("/api/posts/{postId}/comments", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].text").value("Test comment"))
                .andExpect(jsonPath("$[0].postId").value(1));

        verify(commentService, times(1)).getCommentsByPostId(1L);
    }

    @Test
    void getCommentsByPostId_InvalidPostId_Returns200() throws Exception {
        // when & then
        mockMvc.perform(get("/api/posts/{postId}/comments", 0L))
                .andExpect(status().isOk());

        verify(commentService, never()).getCommentsByPostId(anyLong());
    }

    @Test
    void getCommentById_Success() throws Exception {
        // given
        when(commentService.getCommentById(1L, 1L)).thenReturn(commentResponse);

        // when & then
        mockMvc.perform(get("/api/posts/{postId}/comments/{commentId}", 1L, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("Test comment"));

        verify(commentService, times(1)).getCommentById(1L, 1L);
    }

    @Test
    void createComment_Success() throws Exception {
        // given
        CommentRequest request = CommentRequest.builder()
                .text("New comment")
                .postId(1L)
                .build();

        when(commentService.createComment(eq(1L), any(CommentRequest.class))).thenReturn(commentResponse);

        // when & then
        mockMvc.perform(post("/api/posts/{postId}/comments", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("Test comment"));

        verify(commentService, times(1)).createComment(eq(1L), any(CommentRequest.class));
    }

    @Test
    void updateComment_Success() throws Exception {
        // given
        UpdateCommentRequest request = UpdateCommentRequest.builder()
                .id(1L)
                .text("Updated comment")
                .postId(1L)
                .build();

        when(commentService.updateComment(eq(1L), eq(1L), any(UpdateCommentRequest.class))).thenReturn(commentResponse);

        // when & then
        mockMvc.perform(put("/api/posts/{postId}/comments/{commentId}", 1L, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(commentService, times(1)).updateComment(eq(1L), eq(1L), any(UpdateCommentRequest.class));
    }

    @Test
    void updateComment_WithMismatchedIds_ReturnsBadRequest() throws Exception {
        // given
        Long postId = 1L;
        Long commentId = 2L;

        UpdateCommentRequest request = UpdateCommentRequest.builder()
                .id(1L)
                .text("Updated comment")
                .postId(1L)
                .build();

        // when & then
        mockMvc.perform(put("/api/posts/{postId}/comments/{commentId}", postId, commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(commentService, never()).updateComment(anyLong(), anyLong(), any(UpdateCommentRequest.class));
    }

    @Test
    void updateComment_WithMismatchedPostId_ReturnsBadRequest() throws Exception {
        // given
        Long postId = 1L;
        Long commentId = 2L;

        UpdateCommentRequest request = UpdateCommentRequest.builder()
                .id(2L)
                .text("Updated comment")
                .postId(999L)
                .build();

        // when & then
        mockMvc.perform(put("/api/posts/{postId}/comments/{commentId}", postId, commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(commentService, never()).updateComment(anyLong(), anyLong(), any(UpdateCommentRequest.class));
    }

    @Test
    void updateComment_WithBothIdsMismatched_ReturnsBadRequest() throws Exception {
        // given
        Long postId = 1L;
        Long commentId = 2L;

        UpdateCommentRequest request = UpdateCommentRequest.builder()
                .id(999L)
                .text("Updated comment")
                .postId(888L)
                .build();

        // when & then
        mockMvc.perform(put("/api/posts/{postId}/comments/{commentId}", postId, commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(commentService, never()).updateComment(anyLong(), anyLong(), any(UpdateCommentRequest.class));
    }

    @Test
    void deleteComment_Success() throws Exception {
        // given
        doNothing().when(commentService).deleteComment(1L, 1L);

        // when & then
        mockMvc.perform(delete("/api/posts/{postId}/comments/{commentId}", 1L, 1L))
                .andExpect(status().isOk());

        verify(commentService, times(1)).deleteComment(1L, 1L);
    }
}
