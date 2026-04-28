package ru.blogback.myblogbackapp.service;

import ru.blogback.myblogbackapp.dto.request.PostRequest;
import ru.blogback.myblogbackapp.dto.request.UpdatePostRequest;
import ru.blogback.myblogbackapp.dto.response.PostResponse;
import ru.blogback.myblogbackapp.dto.response.PostsListResponse;

public interface PostService {

    PostResponse createPost(PostRequest request);

    PostResponse getPostById(Long id);

    PostsListResponse getPosts(String search, int pageNumber, int pageSize);

    PostResponse updatePost(UpdatePostRequest request);

    void deletePost(Long id);

    int incrementLikes(Long id);

    void updateImage(Long postId, String imageBase64);

    String getImage(Long postId);
}


