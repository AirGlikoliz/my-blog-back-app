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
import ru.blogback.myblogbackapp.dao.mapper.PostRowMapper;
import ru.blogback.myblogbackapp.model.Post;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
@Sql(scripts = "/sql/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Import({PostDaoImpl.class, PostRowMapper.class, TestDatabaseConfig.class})

class PostDaoIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PostDao postDao;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM posts");
    }

    @Test
    void addPost_Success() {
        // given
        Post post = Post.builder()
                .title("Integration Test Post")
                .text("Integration test content")
                .tags(List.of("integration", "test"))
                .likesCount(0)
                .commentsCount(0)
                .build();

        // when
        Post saved = postDao.save(post);

        // then
        assertNotNull(saved.getId());
        assertEquals("Integration Test Post", saved.getTitle());
        assertEquals(2, saved.getTags().size());
        assertTrue(saved.getTags().contains("integration"));
        assertTrue(saved.getTags().contains("test"));
    }

    @Test
    void findById_Success() {
        // given
        Post post = Post.builder()
                .title("Find Me")
                .text("Content")
                .tags(List.of("test"))
                .build();
        Post saved = postDao.save(post);

        // when
        var found = postDao.findById(saved.getId());

        // then
        assertTrue(found.isPresent());
        assertEquals("Find Me", found.get().getTitle());
        assertEquals(1, found.get().getTags().size());
        assertEquals("test", found.get().getTags().get(0));
    }

    @Test
    void deletePost_Success() {
        // given
        Post post = Post.builder()
                .title("Post to Delete")
                .text("Content")
                .tags(List.of())
                .build();
        Post saved = postDao.save(post);

        // when
        int deleted = postDao.deleteById(saved.getId());

        // then
        assertEquals(1, deleted);
        assertFalse(postDao.findById(saved.getId()).isPresent());
    }

    @Test
    void filterPostsBySearch_Success() {
        // given
        Post post1 = Post.builder()
                .title("Java Programming")
                .text("Learning Java")
                .tags(List.of("java"))
                .build();
        Post post2 = Post.builder()
                .title("Spring Framework")
                .text("Learning Spring")
                .tags(List.of("spring"))
                .build();

        postDao.save(post1);
        postDao.save(post2);

        // when
        List<Post> found = postDao.findAllWithPagination("Java", 0, 10);

        // then
        assertEquals(1, found.size());
        assertTrue(found.get(0).getTitle().contains("Java"));
    }

    @Test
    void filterPostsByTag_Success() throws Exception {
        // given
        Post post1 = Post.builder()
                .title("Post with Java")
                .text("Content about Java")
                .tags(List.of("java", "programming"))
                .build();
        Post post2 = Post.builder()
                .title("Post with Python")
                .text("Content about Python")
                .tags(List.of("python", "programming"))
                .build();

        postDao.save(post1);
        postDao.save(post2);

        // when - ищем по тегу java (JSON строка содержит java)
        List<Post> found = postDao.findAllWithPagination("java", 0, 10);

        // then
        assertEquals(1, found.size());
        assertEquals("Post with Java", found.get(0).getTitle());
    }

    @Test
    void pagination_Success() {
        // given
        for (int i = 1; i <= 10; i++) {
            Post post = Post.builder()
                    .title("Post " + i)
                    .text("Content " + i)
                    .tags(List.of("test"))
                    .build();
            postDao.save(post);
        }

        // when
        List<Post> firstPage = postDao.findAllWithPagination(null, 0, 5);
        List<Post> secondPage = postDao.findAllWithPagination(null, 5, 5);

        // then
        assertEquals(5, firstPage.size());
        assertEquals(5, secondPage.size());
        assertNotEquals(firstPage.get(0).getId(), secondPage.get(0).getId());
    }

    @Test
    void updatePost_Success() {
        // given
        Post post = Post.builder()
                .title("Original Title")
                .text("Original content")
                .tags(List.of("original"))
                .build();
        Post saved = postDao.save(post);

        // when
        saved.setTitle("Updated Title");
        saved.setText("Updated content");
        saved.setTags(List.of("updated", "new"));
        int updated = postDao.update(saved);

        // then
        assertEquals(1, updated);

        var found = postDao.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Updated Title", found.get().getTitle());
        assertEquals("Updated content", found.get().getText());
        assertEquals(2, found.get().getTags().size());
        assertTrue(found.get().getTags().contains("updated"));
        assertTrue(found.get().getTags().contains("new"));
    }

    @Test
    void incrementLikes_Success() {
        // given
        Post post = Post.builder()
                .title("Post for Likes")
                .text("Content")
                .tags(List.of())
                .likesCount(0)
                .build();
        Post saved = postDao.save(post);

        // when
        int updated = postDao.incrementLikes(saved.getId());

        // then
        assertEquals(1, updated);

        var found = postDao.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals(1, found.get().getLikesCount());
    }

    @Test
    void updateCommentsCount_Success() {
        // given
        Post post = Post.builder()
                .title("Post for Comments")
                .text("Content")
                .tags(List.of())
                .commentsCount(0)
                .build();
        Post saved = postDao.save(post);

        // when
        int updated = postDao.updateCommentsCount(saved.getId(), 1);

        // then
        assertEquals(1, updated);

        var found = postDao.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals(1, found.get().getCommentsCount());

        // add another comment
        postDao.updateCommentsCount(saved.getId(), 1);
        found = postDao.findById(saved.getId());
        assertEquals(2, found.get().getCommentsCount());
    }

    @Test
    void updateImage_Success() {
        // given
        Post post = Post.builder()
                .title("Post with Image")
                .text("Content")
                .tags(List.of("image"))
                .build();
        Post saved = postDao.save(post);

        String base64Image = "data:image/jpeg;base64,/9j/SDFSDFSDF1233123sad231123ssA";

        // when
        int updated = postDao.updateImage(saved.getId(), base64Image);

        // then
        assertEquals(1, updated);

        Optional<String> foundImage = postDao.findImageById(saved.getId());
        assertTrue(foundImage.isPresent());
        assertEquals(base64Image, foundImage.get());
    }

    @Test
    void updateImage_PostNotFound_ReturnsZero() {
        // when
        int updated = postDao.updateImage(999L, "some image data");

        // then
        assertEquals(0, updated);
    }

    @Test
    void findImageById_Success() {
        // given
        Post post = Post.builder()
                .title("Post for Image")
                .text("Content")
                .tags(List.of())
                .build();
        Post saved = postDao.save(post);

        String base64Image = "data:image/png;base64,SDFSDFSDF1233123sad231123ssA";
        postDao.updateImage(saved.getId(), base64Image);

        // when
        Optional<String> foundImage = postDao.findImageById(saved.getId());

        // then
        assertTrue(foundImage.isPresent());
        assertEquals(base64Image, foundImage.get());
    }

    @Test
    void findImageById_NotFound_ReturnsEmpty() {
        // when
        Optional<String> foundImage = postDao.findImageById(999L);

        // then
        assertFalse(foundImage.isPresent());
    }

    @Test
    void updateImage_UpdatesExistingImage() {
        // given
        Post post = Post.builder()
                .title("Post for Image Update")
                .text("Content")
                .tags(List.of())
                .build();
        Post saved = postDao.save(post);

        String firstImage = "data:image/jpeg;base64,first_image_data";
        String secondImage = "data:image/png;base64,second_image_data";

        postDao.updateImage(saved.getId(), firstImage);

        // when
        postDao.updateImage(saved.getId(), secondImage);

        // then
        Optional<String> foundImage = postDao.findImageById(saved.getId());
        assertTrue(foundImage.isPresent());
        assertEquals(secondImage, foundImage.get());
    }
}