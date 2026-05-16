package ru.blogback.myblogbackapp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import ru.blogback.myblogbackapp.config.TestDatabaseConfig;
import ru.blogback.myblogbackapp.dao.mapper.CommentRowMapper;
import ru.blogback.myblogbackapp.model.Comment;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
@Sql(scripts = "/sql/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Import({CommentDaoImpl.class, CommentRowMapper.class, TestDatabaseConfig.class})
class CommentDaoIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CommentDao commentDao;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("INSERT INTO posts (id, title, text) VALUES (1, 'Test Post', 'Content')");
    }

    @Test
    void addComment_Success() {
        Comment comment = Comment.builder()
                .text("Test comment")
                .postId(1L)
                .build();

        Comment saved = commentDao.save(comment);

        assertNotNull(saved.getId());
        assertEquals("Test comment", saved.getText());
        assertEquals(1L, saved.getPostId());
    }

    @Test
    void findById_Success() {
        Comment comment = Comment.builder()
                .text("Find me")
                .postId(1L)
                .build();
        Comment saved = commentDao.save(comment);

        Optional<Comment> found = commentDao.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Find me", found.get().getText());
    }

    @Test
    void findById_NotFound() {
        Optional<Comment> found = commentDao.findById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    void findAllByPostId_Success() {
        for (int i = 1; i <= 3; i++) {
            Comment comment = Comment.builder()
                    .text("Comment " + i)
                    .postId(1L)
                    .build();
            commentDao.save(comment);
        }

        List<Comment> comments = commentDao.findByPostId(1L);

        assertEquals(3, comments.size());
    }

    @Test
    void findAllByPostId_Empty() {
        List<Comment> comments = commentDao.findByPostId(999L);

        assertTrue(comments.isEmpty());
    }

    @Test
    void updateComment_Success() {
        Comment comment = Comment.builder()
                .text("Original text")
                .postId(1L)
                .build();
        Comment saved = commentDao.save(comment);

        saved.setText("Updated text");
        int updated = commentDao.update(saved);

        assertEquals(1, updated);

        Optional<Comment> found = commentDao.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Updated text", found.get().getText());
    }

    @Test
    void deleteById_Success() {
        Comment comment = Comment.builder()
                .text("To delete")
                .postId(1L)
                .build();
        Comment saved = commentDao.save(comment);

        int deleted = commentDao.deleteById(saved.getId());

        assertEquals(1, deleted);
        assertFalse(commentDao.findById(saved.getId()).isPresent());
    }

    @Test
    void belongsToPost_True() {
        Comment comment = Comment.builder()
                .text("Comment")
                .postId(1L)
                .build();
        Comment saved = commentDao.save(comment);

        boolean belongs = commentDao.belongsToPost(saved.getId(), 1L);

        assertTrue(belongs);
    }

    @Test
    void belongsToPost_False() {
        Comment comment = Comment.builder()
                .text("Comment")
                .postId(1L)
                .build();
        Comment saved = commentDao.save(comment);

        boolean belongs = commentDao.belongsToPost(saved.getId(), 999L);

        assertFalse(belongs);
    }
}