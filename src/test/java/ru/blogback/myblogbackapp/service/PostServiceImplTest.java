package ru.blogback.myblogbackapp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import ru.blogback.myblogbackapp.dao.PostDao;
import ru.blogback.myblogbackapp.dto.request.PostRequest;
import ru.blogback.myblogbackapp.dto.request.UpdatePostRequest;
import ru.blogback.myblogbackapp.dto.response.PostResponse;
import ru.blogback.myblogbackapp.dto.response.PostsListResponse;
import ru.blogback.myblogbackapp.exception.ResourceNotFoundException;
import ru.blogback.myblogbackapp.mapper.PostMapper;
import ru.blogback.myblogbackapp.model.Post;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = PostServiceImpl.class)
class PostServiceImplTest {

    @MockBean
    private PostDao postDao;

    @MockBean
    private PostMapper postMapper;

    @Autowired
    private PostServiceImpl postService;

    private Post post;
    private PostRequest postRequest;
    private PostResponse postResponse;
    private UpdatePostRequest updateRequest;

    @BeforeEach
    void setUp() {
        post = Post.builder()
                .id(1L)
                .title("Test Post")
                .text("Test content")
                .tags(List.of("java", "test"))
                .likesCount(0)
                .commentsCount(0)
                .build();

        postRequest = PostRequest.builder()
                .title("Test Post")
                .text("Test content")
                .tags(List.of("java", "test"))
                .build();

        postResponse = PostResponse.builder()
                .id(1L)
                .title("Test Post")
                .text("Test content")
                .tags(List.of("java", "test"))
                .likesCount(0)
                .commentsCount(0)
                .build();

        updateRequest = UpdatePostRequest.builder()
                .id(1L)
                .title("Updated Post")
                .text("Updated content")
                .tags(List.of("java", "updated"))
                .build();
    }

    @Test
    void createPost_Success() {
        // given
        when(postMapper.toModel(postRequest)).thenReturn(post);
        when(postDao.save(any(Post.class))).thenReturn(post);
        when(postMapper.toResponse(post)).thenReturn(postResponse);

        // when
        PostResponse result = postService.createPost(postRequest);

        // then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Post", result.getTitle());

        verify(postDao, times(1)).save(any(Post.class));
        verify(postMapper, times(1)).toModel(postRequest);
        verify(postMapper, times(1)).toResponse(post);
    }

    @Test
    void getPostById_Success() {
        // given
        when(postDao.findById(1L)).thenReturn(Optional.of(post));
        when(postMapper.toResponse(post)).thenReturn(postResponse);

        // when
        PostResponse result = postService.getPostById(1L);

        // then
        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(postDao, times(1)).findById(1L);
    }

    @Test
    void getPostById_NotFound_ThrowsException() {
        // given
        when(postDao.findById(999L)).thenReturn(Optional.empty());

        // when & then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> postService.getPostById(999L));

        assertEquals("Post not found with id: 999", exception.getMessage());

        verify(postDao, times(1)).findById(999L);
    }

    @Test
    void getPosts_WithSearch_Success() {
        // given
        String search = "java";
        int pageNumber = 1;
        int pageSize = 5;
        int offset = 0;

        List<Post> posts = List.of(post);
        when(postDao.findAllWithPagination(search, offset, pageSize)).thenReturn(posts);
        when(postDao.countBySearch(search)).thenReturn(1);
        when(postMapper.toResponse(any(Post.class))).thenReturn(postResponse);

        // when
        PostsListResponse result = postService.getPosts(search, pageNumber, pageSize);

        // then
        assertNotNull(result);
        assertEquals(1, result.posts().size());
        assertFalse(result.hasPrev());
        assertFalse(result.hasNext());
        assertEquals(1, result.lastPage());

        verify(postDao, times(1)).findAllWithPagination(search, offset, pageSize);
        verify(postDao, times(1)).countBySearch(search);
    }

    @Test
    void getPosts_WithEmptyResult_Success() {
        // given
        when(postDao.findAllWithPagination(anyString(), anyInt(), anyInt())).thenReturn(new ArrayList<>());
        when(postDao.countBySearch(anyString())).thenReturn(0);

        // when
        PostsListResponse result = postService.getPosts("nonexistent", 1, 5);

        // then
        assertNotNull(result);
        assertTrue(result.posts().isEmpty());
        assertEquals(1, result.lastPage());
    }

    @Test
    void updatePost_Success() {
        // given
        when(postDao.findById(1L)).thenReturn(Optional.of(post));
        when(postDao.update(any(Post.class))).thenReturn(1);
        when(postDao.findById(1L)).thenReturn(Optional.of(post));
        when(postMapper.toResponse(post)).thenReturn(postResponse);

        // when
        PostResponse result = postService.updatePost(updateRequest);

        // then
        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(postDao, times(2)).findById(1L);
        verify(postDao, times(1)).update(any(Post.class));
    }

    @Test
    void deletePost_Success() {
        // given
        when(postDao.existsById(1L)).thenReturn(true);
        when(postDao.deleteById(1L)).thenReturn(1);

        // when
        postService.deletePost(1L);

        // then
        verify(postDao, times(1)).existsById(1L);
        verify(postDao, times(1)).deleteById(1L);
    }

    @Test
    void deletePost_NotFound_ThrowsException() {
        // given
        when(postDao.existsById(999L)).thenReturn(false);

        // when & then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> postService.deletePost(999L));

        assertEquals("Post not found with id: 999", exception.getMessage());

        verify(postDao, times(1)).existsById(999L);
        verify(postDao, never()).deleteById(anyLong());
    }

    @Test
    void incrementLikes_Success() {
        // given
        when(postDao.existsById(1L)).thenReturn(true);
        when(postDao.incrementLikes(1L)).thenReturn(1);
        when(postDao.findById(1L)).thenReturn(Optional.of(post));
        post.setLikesCount(6);

        // when
        int result = postService.incrementLikes(1L);

        // then
        assertEquals(6, result);

        verify(postDao, times(1)).existsById(1L);
        verify(postDao, times(1)).incrementLikes(1L);
    }
}