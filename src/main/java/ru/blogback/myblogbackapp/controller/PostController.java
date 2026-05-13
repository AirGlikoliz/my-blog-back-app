package ru.blogback.myblogbackapp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.blogback.myblogbackapp.dto.request.PostRequest;
import ru.blogback.myblogbackapp.dto.request.UpdatePostRequest;
import ru.blogback.myblogbackapp.dto.response.PostResponse;
import ru.blogback.myblogbackapp.dto.response.PostsListResponse;
import ru.blogback.myblogbackapp.exception.ResourceNotFoundException;
import ru.blogback.myblogbackapp.service.PostService;

import java.util.Base64;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Slf4j
public class PostController {

    private final PostService postService;

    @GetMapping
    public ResponseEntity<PostsListResponse> getPosts(@RequestParam(name = "search", required = false, defaultValue = "") String search,
            @RequestParam(name = "pageNumber", defaultValue = "1") int pageNumber,
            @RequestParam(name = "pageSize", defaultValue = "5") int pageSize) {
        log.info("GET /api/posts - search: {}, page: {}, size: {}", search, pageNumber, pageSize);

        PostsListResponse response = postService.getPosts(search, pageNumber, pageSize);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable("id") Long id) {
        log.info("GET /api/posts/{} - getting post", id);

        PostResponse response = postService.getPostById(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostRequest request) {
        log.info("POST /api/posts - creating new post");

        PostResponse response = postService.createPost(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(@PathVariable("id") Long id, @Valid @RequestBody UpdatePostRequest request) {
        log.info("PUT /api/posts/{} - updating post", id);

        if (!request.id().equals(id)) {
            return ResponseEntity.badRequest().build();
        }

        PostResponse response = postService.updatePost(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable("id") Long id) {
        log.info("DELETE /api/posts/{} - deleting post", id);

        postService.deletePost(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/likes")
    public ResponseEntity<Integer> incrementLikes(@PathVariable("id") Long id) {
        log.info("POST /api/posts/{}/likes - incrementing likes", id);

        return ResponseEntity.ok(postService.incrementLikes(id));
    }


    @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updateImage(@PathVariable("id") Long id, @RequestParam("image") MultipartFile file) {

        log.info("PUT /api/posts/{}/image - updating image, filename: {}", id, file.getOriginalFilename());

        try {
            byte[] bytes = file.getBytes();
            String base64Image = Base64.getEncoder().encodeToString(bytes);

            String mimeType = file.getContentType();
            String base64WithPrefix = "data:" + mimeType + ";base64," + base64Image;

            postService.updateImage(id, base64WithPrefix);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Failed to upload image for post {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = "/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable("id") Long id) {
        log.info("GET /api/posts/{}/image - fetching image", id);

        try {
            String base64WithPrefix = postService.getImage(id);

            if (base64WithPrefix == null || base64WithPrefix.isBlank()) {
                return ResponseEntity.notFound().build();
            }

            String[] parts = base64WithPrefix.split(",");
            if (parts.length != 2) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            String mimeType = "image/jpeg";
            if (parts[0].contains("image/png")) {
                mimeType = "image/png";
            } else if (parts[0].contains("image/jpg")) {
                mimeType = "image/jpg";
            } else if (parts[0].contains("image/gif")) {
                mimeType = "image/gif";
            }

            byte[] imageBytes = Base64.getDecoder().decode(parts[1]);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(mimeType))
                    .contentLength(imageBytes.length)
                    .body(imageBytes);

        } catch (ResourceNotFoundException e) {
            log.warn("Image not found for post {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            log.error("Invalid base64 format: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            log.error("Failed to get image for post {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
