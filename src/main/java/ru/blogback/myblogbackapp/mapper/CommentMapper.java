package ru.blogback.myblogbackapp.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import ru.blogback.myblogbackapp.dto.request.CommentRequest;
import ru.blogback.myblogbackapp.dto.request.UpdateCommentRequest;
import ru.blogback.myblogbackapp.dto.response.CommentResponse;
import ru.blogback.myblogbackapp.model.Comment;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CommentMapper {

    CommentResponse toResponse(Comment comment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Comment toModel(CommentRequest request);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateModel(UpdateCommentRequest request, @MappingTarget Comment comment);

    List<CommentResponse> toResponseList(List<Comment> comments);
}
