package ru.blogback.myblogbackapp.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.blogback.myblogbackapp.dao.mapper.CommentRowMapper;
import ru.blogback.myblogbackapp.model.Comment;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class CommentDaoImpl implements CommentDao {

    private final JdbcTemplate jdbcTemplate;
    private final CommentRowMapper commentRowMapper;

    @Autowired
    public CommentDaoImpl(JdbcTemplate jdbcTemplate, CommentRowMapper commentRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.commentRowMapper = commentRowMapper;
    }

    @Override
    public Comment save(Comment comment) {
        String sql = "INSERT INTO comments (text, post_id) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, comment.getText());
            ps.setLong(2, comment.getPostId());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            comment.setId(key.longValue());
        }

        return comment;
    }

    @Override
    public Optional<Comment> findById(Long id) {
        String sql = "SELECT * FROM comments WHERE id = ?";

        try {
            Comment comment = jdbcTemplate.queryForObject(sql, commentRowMapper, id);
            return Optional.ofNullable(comment);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Comment> findByPostId(Long postId) {
        String sql = "SELECT * FROM comments WHERE post_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, commentRowMapper, postId);
    }

    @Override
    public int update(Comment comment) {
        String sql = "UPDATE comments SET text = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        return jdbcTemplate.update(sql, comment.getText(), comment.getId());
    }

    @Override
    public int deleteById(Long id) {
        String sql = "DELETE FROM comments WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    @Override
    public boolean belongsToPost(Long commentId, Long postId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM comments WHERE id = ? AND post_id = ?)";
        return jdbcTemplate.queryForObject(sql, Boolean.class, commentId, postId);
    }
}
