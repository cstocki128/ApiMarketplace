package com.hackerrank.sample.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RatingInfoDto {
    private Double average;
    private Integer total;
    private List<ReviewDto> recentReviews;
}
