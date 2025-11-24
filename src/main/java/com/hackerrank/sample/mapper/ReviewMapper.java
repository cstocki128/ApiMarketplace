package com.hackerrank.sample.mapper;

import com.hackerrank.sample.dto.ReviewDto;
import com.hackerrank.sample.dto.SellerDto;
import com.hackerrank.sample.dto.request.CreateReviewRequestDto;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.model.Review;
import com.hackerrank.sample.model.User;
import org.mapstruct.*;

import java.util.List;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface ReviewMapper {

    // Entity → DTO
    @Mapping(target = "reviewerDto", source = "reviewer", qualifiedByName = "mapReviewerDtoInfo")
    ReviewDto toDto(Review review);

    // Lista de Entity → Lista de DTO
    List<ReviewDto> toDtoList(List<Review> reviews);

    @Named("mapReviewerDtoInfo")
    default SellerDto mapReviewerDtoInfo(User reviewer) {
        if (reviewer == null) return null;

        return SellerDto.builder()
                .username(reviewer.getUsername())
                .email(reviewer.getEmail())
                .fullName(reviewer.getFullName())
                .build();
    }
}
