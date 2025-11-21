package com.hackerrank.sample.mapper;

import com.hackerrank.sample.dto.SellerDto;
import com.hackerrank.sample.dto.request.CreateUserRequestDto;
import com.hackerrank.sample.dto.response.UserResponseDto;
import com.hackerrank.sample.model.User;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface UserMapper {

    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    SellerDto toSellerInfoDto(User user);

    // DTO → Entity
    @Mapping(target = "profilePicture", ignore = true)
    @Mapping(target = "itemsForSale", ignore = true)
    @Mapping(target = "reviewsWritten", ignore = true)
    User toEntity(CreateUserRequestDto request);

    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    UserResponseDto toResponseDto(User user);

}
