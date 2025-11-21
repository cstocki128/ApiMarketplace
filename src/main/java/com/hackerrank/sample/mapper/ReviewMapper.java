package com.hackerrank.sample.mapper;

import com.hackerrank.sample.dto.ReviewDto;
import com.hackerrank.sample.dto.request.CreateReviewRequestDto;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.model.Review;
import com.hackerrank.sample.model.User;
import org.mapstruct.Context;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface ReviewMapper {

    // Entity → DTO
    @Mapping(target = "reviewerUsername", source = "reviewer.username")
    @Mapping(target = "reviewerFullName", expression = "java(review.getReviewer().getFullName())")
    ReviewDto toDto(Review review);

    // Lista de Entity → Lista de DTO
    List<ReviewDto> toDtoList(List<Review> reviews);


}
