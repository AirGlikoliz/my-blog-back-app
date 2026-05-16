package ru.blogback.myblogbackapp.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import ru.blogback.myblogbackapp.dto.request.PostRequest;
import ru.blogback.myblogbackapp.dto.request.UpdatePostRequest;
import ru.blogback.myblogbackapp.dto.response.PostResponse;
import ru.blogback.myblogbackapp.model.Post;

import java.util.ArrayList;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface PostMapper {

    PostResponse toResponse(Post post);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "likesCount", constant = "0")
    @Mapping(target = "commentsCount", constant = "0")
    @Mapping(target = "imageBase64", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Post toModel(PostRequest request);

    //Были ошибки потому что из бд приходит неизменяемая коллекция и генерируемые методы mapstruct не работали
    default void updatePostFromRequest(UpdatePostRequest request, Post post) {
        if (request == null || post == null) return;

        post.setTitle(request.title());
        post.setText(request.text());

        if (request.tags() != null) {
            post.setTags(new ArrayList<>(request.tags()));
        } else {
            post.setTags(new ArrayList<>());
        }
    }
}
