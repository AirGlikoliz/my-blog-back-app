package ru.blogback.myblogbackapp.dao.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import ru.blogback.myblogbackapp.model.Post;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PostRowMapper implements RowMapper<Post> {

    private final ObjectMapper objectMapper;

    @Override
    public Post mapRow(ResultSet rs, int rowNum) throws SQLException {
        List<String> tags = new ArrayList<>();
        String tagsJson = rs.getString("tags");
        if (tagsJson != null && !tagsJson.isBlank()) {
            try {
                String normalized = normalizeJson(tagsJson);
                tags = objectMapper.readValue(normalized, new TypeReference<List<String>>() {});
            } catch (Exception e) {
                tags = new ArrayList<>();
            }
        }

        return Post.builder()
                .id(rs.getLong("id"))
                .title(rs.getString("title"))
                .text(rs.getString("text"))
                .tags(tags)
                .likesCount(rs.getInt("likes_count"))
                .commentsCount(rs.getInt("comments_count"))
                .imageBase64(rs.getString("image_base64"))
                .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
                .build();
    }

    //Это нужно для тестов с h2, потому что там некорректно сохраняется json, а в postgres всё хорошо
    private String normalizeJson(String json) {
        if (json == null) return "[]";

        if (json.startsWith("[") && json.endsWith("]")) {
            return json;
        }

        if (json.startsWith("\"") && json.endsWith("\"")) {
            json = json.substring(1, json.length() - 1);
        }
        json = json.replace("\\\"", "\"");
        return json;
    }
}