package ru.blogback.myblogbackapp.dao;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.blogback.myblogbackapp.dao.mapper.PostRowMapper;
import ru.blogback.myblogbackapp.model.Post;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PostDaoImpl implements PostDao {

    private final JdbcTemplate jdbcTemplate;
    private final PostRowMapper postRowMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Post save(Post post) {
        String sql = """
            INSERT INTO posts (title, text, tags, likes_count, comments_count, image_base64)
            VALUES (?, ?, ?::json, ?, ?, ?)
        """;

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getText());
            ps.setString(3, toJson(post.getTags()));
            ps.setInt(4, post.getLikesCount() != null ? post.getLikesCount() : 0);
            ps.setInt(5, post.getCommentsCount() != null ? post.getCommentsCount() : 0);
            ps.setString(6, post.getImageBase64());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            post.setId(key.longValue());
        }
        return post;
    }

    @Override
    public Optional<Post> findById(Long id) {
        String sql = "SELECT * FROM posts WHERE id = ?";

        try {
            Post post = jdbcTemplate.queryForObject(sql, postRowMapper, id);
            return Optional.ofNullable(post);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Post> findAllWithPagination(String search, int offset, int limit) {
        String searchPattern = (search == null || search.isBlank()) ? null : "%" + search + "%";

        String sql;
        Object[] params;

        if (searchPattern == null) {
            sql = """
                SELECT * FROM posts 
                ORDER BY created_at DESC 
                LIMIT ? OFFSET ?
            """;
            params = new Object[]{limit, offset};
        } else {
            sql = """
                SELECT * FROM posts 
                WHERE title ILIKE ? OR text ILIKE ? OR tags ILIKE ?
                ORDER BY created_at DESC 
                LIMIT ? OFFSET ?
            """;
            params = new Object[]{searchPattern, searchPattern, searchPattern, limit, offset};
        }
        return jdbcTemplate.query(sql, postRowMapper, params);
    }

    @Override
    public int countBySearch(String search) {
        String searchPattern = (search == null || search.isBlank()) ? null : "%" + search + "%";

        if (searchPattern == null) {
            String sql = "SELECT COUNT(*) FROM posts";
            return jdbcTemplate.queryForObject(sql, Integer.class);
        } else {
            String sql = "SELECT COUNT(*) FROM posts WHERE title ILIKE ? OR text ILIKE ? OR tags ILIKE ?";
            return jdbcTemplate.queryForObject(sql, Integer.class, searchPattern, searchPattern, searchPattern);
        }
    }

    @Override
    public int update(Post post) {
        String sql = """
            UPDATE posts 
            SET title = ?, text = ?, tags = ?::json, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
        """;

        return jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getText());
            ps.setString(3, toJson(post.getTags()));
            ps.setLong(4, post.getId());
            return ps;
        });
    }

    @Override
    public int deleteById(Long id) {
        String sql = "DELETE FROM posts WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    @Override
    public int incrementLikes(Long id) {
        String sql = "UPDATE posts SET likes_count = likes_count + 1 WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    @Override
    public int updateCommentsCount(Long postId, int delta) {
        String sql = "UPDATE posts SET comments_count = comments_count + ? WHERE id = ?";
        return jdbcTemplate.update(sql, delta, postId);
    }

    @Override
    public int updateImage(Long postId, String imageBase64) {
        String sql = "UPDATE posts SET image_base64 = ? WHERE id = ?";
        return jdbcTemplate.update(sql, imageBase64, postId);
    }

    @Override
    public Optional<String> findImageById(Long postId) {
        String sql = "SELECT image_base64 FROM posts WHERE id = ?";

        try {
            String image = jdbcTemplate.queryForObject(sql, String.class, postId);
            return Optional.ofNullable(image);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT EXISTS(SELECT 1 FROM posts WHERE id = ?)";
        return jdbcTemplate.queryForObject(sql, Boolean.class, id);
    }

    private String toJson(List<String> tags) {
        try {
            return objectMapper.writeValueAsString(tags != null ? tags : List.of());
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize tags", e);
        }
    }
}