package com.hackerrank.sample.dto;

import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class ShippingDto {
    private Boolean freeShipping;
    private String mode;
    private Boolean localPickUp;
    private Boolean storePickUp;
    private String logisticType;
    private Integer estimatedDeliveryDays;
}