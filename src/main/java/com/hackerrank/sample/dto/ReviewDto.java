package com.hackerrank.sample.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReviewDto {
    private Long id;
    private String reviewerUsername;
    private String reviewerFullName;
    private Integer rating;
    private String comment;
    private String title;
    private LocalDateTime createdAt;
    private Integer likes;
    private String sellerResponse;
    private LocalDateTime sellerResponseAt;
    private Long version;
}
