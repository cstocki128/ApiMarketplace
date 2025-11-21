package com.hackerrank.sample.dto.response;

import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.SellerDto;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReviewResponseDto {
    private ItemDto item;
    private SellerDto reviewer;
    private Integer rating;
    private String comment;
    private String title;
    private LocalDateTime createdAt;

    private Integer likes;

    private Integer dislikes;
}
