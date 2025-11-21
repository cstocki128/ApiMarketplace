package com.hackerrank.sample.dto;

import com.hackerrank.sample.model.ItemCondition;
import com.hackerrank.sample.model.ItemStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ItemDto {
    private Long id;
    private String title;
    private BigDecimal price;
    private ItemCondition condition;
    private ItemStatus status;
    private Long version;
}
