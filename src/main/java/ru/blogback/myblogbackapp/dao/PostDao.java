package ru.blogback.myblogbackapp.dao;

import ru.blogback.myblogbackapp.model.Post;

import java.util.List;
import java.util.Optional;

public interface PostDao {

    Post save(Post post);

    Optional<Post> findById(Long id);

    List<Post> findAllWithPagination(String search, int offset, int limit);

    int countBySearch(String search);

    int update(Post post);

    int deleteById(Long id);

    int incrementLikes(Long id);

    int updateCommentsCount(Long postId, int delta);

    int updateImage(Long postId, String imageBase64);

    Optional<String> findImageById(Long postId);

    boolean existsById(Long id);
}
