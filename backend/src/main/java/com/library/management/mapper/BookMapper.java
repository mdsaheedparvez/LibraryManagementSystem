package com.library.management.mapper;

import com.library.management.dto.request.BookRequest;
import com.library.management.dto.response.BookResponse;
import com.library.management.entity.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BookMapper {

    @Mapping(target = "authorName", source = "author.name")
    @Mapping(target = "authorId", source = "author.id")
    @Mapping(target = "publisherName", source = "publisher.name")
    @Mapping(target = "publisherId", source = "publisher.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "categoryId", source = "category.id")
    BookResponse toResponse(Book book);
}
