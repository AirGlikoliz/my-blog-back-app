package ru.blogback.myblogbackapp.dao;


import ru.blogback.myblogbackapp.model.Comment;

import java.util.List;
import java.util.Optional;

public interface CommentDao {

    Comment save(Comment comment);

    Optional<Comment> findById(Long id);

    List<Comment> findByPostId(Long postId);

    int update(Comment comment);

    int deleteById(Long id);

    boolean belongsToPost(Long commentId, Long postId);
}
