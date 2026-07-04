package com.library.management.mapper;

import com.library.management.dto.response.UserResponse;
import com.library.management.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    @Mapping(target = "roles", expression = "java(user.getRoles().stream().map(r -> r.getName().name()).collect(java.util.stream.Collectors.toSet()))")
    UserResponse toResponse(User user);
}
