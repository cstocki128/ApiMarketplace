package com.hackerrank.sample.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReviewDto {
    private Long id;
    private SellerDto reviewerDto; //reviewerDto = SellerDto
    private Integer rating;
    private String title;
    private LocalDateTime createdAt;
}
