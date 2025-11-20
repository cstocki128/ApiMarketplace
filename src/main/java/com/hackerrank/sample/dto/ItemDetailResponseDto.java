package com.hackerrank.sample.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemDetailResponseDto {
    private String id;
    private String title;
    private String description;
    private PriceInfoDto price;
    private Integer availableQuantity;
    private Integer soldQuantity;
    private String condition;
    private String status;
    private SellerDto seller;
    private CategoryDto category;
    private List<PictureDto> pictures;
    private List<AttributeDto> attributes;
    private ShippingDto shipping;
    private Set<String> tags;
    private String warranty;
    private RatingInfoDto rating;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
    private String permalink;
}
