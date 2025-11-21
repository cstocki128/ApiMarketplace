package com.hackerrank.sample.dto.response;

import com.hackerrank.sample.dto.*;
import lombok.*;

import java.math.BigDecimal;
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
    private BigDecimal price;
    private Integer availableQuantity;
    private String condition;
    private String status;
    private SellerDto seller;
    private CategoryDto category;
    private List<PictureDto> pictures;
    private List<AttributeDto> attributes;
    private ShippingDto shipping;
    private Set<String> tags;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
    private Long version;
}
