package ru.blogback.myblogbackapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.blogback.myblogbackapp.config.TestDatabaseConfig;
import ru.blogback.myblogbackapp.dto.request.PostRequest;
import ru.blogback.myblogbackapp.dto.request.UpdatePostRequest;
import ru.blogback.myblogbackapp.dto.response.PostResponse;
import ru.blogback.myblogbackapp.dto.response.PostsListResponse;
import ru.blogback.myblogbackapp.exception.ResourceNotFoundException;
import ru.blogback.myblogbackapp.service.PostService;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestDatabaseConfig.class})
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostService postService;

    @Autowired
    private ObjectMapper objectMapper;

    private PostResponse postResponse;
    private PostsListResponse postsListResponse;

    @BeforeEach
    void setUp() {
        postResponse = PostResponse.builder()
                .id(1L)
                .title("Test Post")
                .text("Test content")
                .tags(List.of("java", "test"))
                .likesCount(0)
                .commentsCount(0)
                .build();

        postsListResponse = PostsListResponse.builder()
                .posts(List.of(postResponse))
                .hasPrev(false)
                .hasNext(false)
                .lastPage(1)
                .build();
    }

    @Test
    void getPosts_Success() throws Exception {
        // given
        when(postService.getPosts(anyString(), anyInt(), anyInt())).thenReturn(postsListResponse);

        // when & then
        mockMvc.perform(get("/api/posts")
                        .param("search", "")
                        .param("pageNumber", "1")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.posts[0].id").value(1))
                .andExpect(jsonPath("$.posts[0].title").value("Test Post"))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(1));

        verify(postService, times(1)).getPosts(anyString(), anyInt(), anyInt());
    }

    @Test
    void getPostById_Success() throws Exception {
        // given
        when(postService.getPostById(1L)).thenReturn(postResponse);

        // when & then
        mockMvc.perform(get("/api/posts/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Post"))
                .andExpect(jsonPath("$.text").value("Test content"));

        verify(postService, times(1)).getPostById(1L);
    }

    @Test
    void getPostById_NotFound_Returns404() throws Exception {
        // given
        when(postService.getPostById(22L)).thenThrow(new ResourceNotFoundException("Post not found"));

        // when & then
        mockMvc.perform(get("/api/posts/{id}", 22L))
                .andExpect(status().isNotFound());

        verify(postService, times(1)).getPostById(22L);
    }

    @Test
    void createPost_Success() throws Exception {
        // given
        PostRequest request = PostRequest.builder()
                .title("New Post")
                .text("New content")
                .tags(List.of("java"))
                .build();

        when(postService.createPost(any(PostRequest.class))).thenReturn(postResponse);

        // when & then
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Post"));

        verify(postService, times(1)).createPost(any(PostRequest.class));
    }

    @Test
    void updatePost_Success() throws Exception {
        // given
        UpdatePostRequest request = UpdatePostRequest.builder()
                .id(1L)
                .title("Updated Post")
                .text("Updated content")
                .tags(List.of("java", "updated"))
                .build();

        when(postService.updatePost(any(UpdatePostRequest.class))).thenReturn(postResponse);

        // when & then
        mockMvc.perform(put("/api/posts/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Post"));

        verify(postService, times(1)).updatePost(any(UpdatePostRequest.class));
    }

    @Test
    void updatePost_IdMismatch_ReturnsBadRequest() throws Exception {
        // given
        UpdatePostRequest request = UpdatePostRequest.builder()
                .id(999L)
                .title("Updated Post")
                .text("Updated content")
                .tags(List.of("java"))
                .build();

        // when & then
        mockMvc.perform(put("/api/posts/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(postService, never()).updatePost(any(UpdatePostRequest.class));
    }

    @Test
    void deletePost_Success() throws Exception {
        // given
        doNothing().when(postService).deletePost(1L);

        // when & then
        mockMvc.perform(delete("/api/posts/{id}", 1L))
                .andExpect(status().isOk());

        verify(postService, times(1)).deletePost(1L);
    }

    @Test
    void deletePost_NotFound_ReturnsOk() throws Exception {
        // given
        doThrow(new ResourceNotFoundException("Post not found")).when(postService).deletePost(22L);

        // when & then
        mockMvc.perform(delete("/api/posts/{id}", 22L))
                .andExpect(status().isNotFound());

        verify(postService, times(1)).deletePost(22L);
    }

    @Test
    void incrementLikes_Success() throws Exception {
        // given
        when(postService.incrementLikes(1L)).thenReturn(5);

        // when & then
        mockMvc.perform(post("/api/posts/{id}/likes", 1L))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));

        verify(postService, times(1)).incrementLikes(1L);
    }

    @Test
    void incrementLikes_PostNotFound() throws Exception {
        // given
        when(postService.incrementLikes(22L)).thenThrow(new ResourceNotFoundException("Post not found"));

        // when & then
        mockMvc.perform(post("/api/posts/{id}/likes", 22L))
                .andExpect(status().isNotFound());

        verify(postService, times(1)).incrementLikes(22L);
    }

    @Test
    void getPosts_WithSearchParams_Success() throws Exception {
        // given
        when(postService.getPosts(eq("java"), eq(2), eq(10))).thenReturn(postsListResponse);

        // when & then
        mockMvc.perform(get("/api/posts")
                        .param("search", "java")
                        .param("pageNumber", "2")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray());

        verify(postService, times(1)).getPosts("java", 2, 10);
    }

    @Test
    void getPosts_EmptyResult_Success() throws Exception {
        // given
        PostsListResponse emptyResponse = PostsListResponse.builder()
                .posts(List.of())
                .hasPrev(false)
                .hasNext(false)
                .lastPage(1)
                .build();

        when(postService.getPosts(anyString(), anyInt(), anyInt())).thenReturn(emptyResponse);

        // when & then
        mockMvc.perform(get("/api/posts")
                        .param("search", "nonexistent")
                        .param("pageNumber", "1")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.posts.length()").value(0));

        verify(postService, times(1)).getPosts(anyString(), anyInt(), anyInt());
    }
}