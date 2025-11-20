package com.hackerrank.sample.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PriceInfoDto {
    private BigDecimal current;
    private BigDecimal original;
    private String currency;
    private Integer discountPercentage;
}
