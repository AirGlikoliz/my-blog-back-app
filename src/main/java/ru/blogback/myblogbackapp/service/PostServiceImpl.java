package ru.blogback.myblogbackapp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.blogback.myblogbackapp.dao.PostDao;
import ru.blogback.myblogbackapp.dto.request.PostRequest;
import ru.blogback.myblogbackapp.dto.request.UpdatePostRequest;
import ru.blogback.myblogbackapp.dto.response.PostResponse;
import ru.blogback.myblogbackapp.dto.response.PostsListResponse;
import ru.blogback.myblogbackapp.exception.ResourceNotFoundException;
import ru.blogback.myblogbackapp.mapper.PostMapper;
import ru.blogback.myblogbackapp.model.Post;
import ru.blogback.myblogbackapp.util.TextUtil;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class PostServiceImpl implements PostService {

    private final PostDao postDao;
    private final PostMapper postMapper;

    private final static int DEFAULT_PAGE_SIZE = 10;

    @Override
    @Transactional
    public PostResponse createPost(PostRequest request) {
        log.info("Creating new post with title: {}", request.title());

        Post post = postMapper.toModel(request);
        Post savedPost = postDao.save(post);

        log.info("Post created successfully with id: {}", savedPost.getId());
        return postMapper.toResponse(savedPost);
    }

    @Override
    public PostResponse getPostById(Long id) {
        log.info("Fetching post by id: {}", id);

        Post post = postDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        PostResponse response = postMapper.toResponse(post);

        return response;
    }

    @Override
    public PostsListResponse getPosts(String search, int pageNumber, int pageSize) {
        log.info("Fetching posts - search: {}, page: {}, size: {}", search, pageNumber, pageSize);

        if (pageNumber < 1) pageNumber = 1;
        if (pageSize < 1) pageSize = DEFAULT_PAGE_SIZE;

        int offset = (pageNumber - 1) * pageSize;

        List<Post> posts = postDao.findAllWithPagination(search, offset, pageSize);
        int totalCount = postDao.countBySearch(search);

        List<PostResponse> postResponses = posts.stream()
                .map(post -> {
                    PostResponse response = postMapper.toResponse(post);
                    if (TextUtil.isLongText(post.getText())) {
                        response.setText(TextUtil.truncateText(post.getText()));
                    }
                    return response;
                })
                .collect(Collectors.toList());

        int totalPages = (totalCount + pageSize - 1) / pageSize;
        boolean hasPrev = pageNumber > 1;
        boolean hasNext = pageNumber < totalPages;

        return PostsListResponse.builder()
                .posts(postResponses)
                .hasPrev(hasPrev)
                .hasNext(hasNext)
                .lastPage(Math.max(totalPages, 1))
                .build();
    }

    @Override
    @Transactional
    public PostResponse updatePost(UpdatePostRequest request) {
        log.info("Updating post with id: {}", request.id());

        Post existingPost = postDao.findById(request.id())
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + request.id()));

        postMapper.updatePostFromRequest(request, existingPost);
        int updated = postDao.update(existingPost);

        if (updated == 0) {
            throw new RuntimeException("Failed to update post with id: " + request.id());
        }

        Post updatedPost = postDao.findById(request.id()).get();

        log.info("Post updated successfully with id: {}", updatedPost.getId());
        return postMapper.toResponse(updatedPost);
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        log.info("Deleting post with id: {}", id);

        if (!postDao.existsById(id)) {
            throw new ResourceNotFoundException("Post not found with id: " + id);
        }

        int deleted = postDao.deleteById(id);

        if (deleted == 0) {
            throw new RuntimeException("Failed to delete post with id: " + id);
        }

        log.info("Post deleted successfully with id: {}", id);
    }

    @Override
    @Transactional
    public int incrementLikes(Long id) {
        log.info("Incrementing likes for post with id: {}", id);

        if (!postDao.existsById(id)) {
            throw new ResourceNotFoundException("Post not found with id: " + id);
        }

        int updated = postDao.incrementLikes(id);

        if (updated == 0) {
            throw new RuntimeException("Failed to increment likes for post with id: " + id);
        }

        Post post = postDao.findById(id).get();

        log.info("Likes incremented successfully for post id: {}, new likes count: {}", id, post.getLikesCount());
        return post.getLikesCount();
    }

    @Override
    @Transactional
    public void updateImage(Long postId, String imageBase64) {
        log.info("Updating image for post with id: {}", postId);

        if (!postDao.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        int updated = postDao.updateImage(postId, imageBase64);

        if (updated == 0) {
            throw new RuntimeException("Failed to update image for post with id: " + postId);
        }

        log.info("Image updated successfully for post id: {}", postId);
    }

    @Override
    public String getImage(Long postId) {
        log.info("Fetching image for post with id: {}", postId);

        if (!postDao.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        return postDao.findImageById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found for post with id: " + postId));
    }
}
