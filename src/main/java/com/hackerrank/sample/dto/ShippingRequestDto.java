package com.hackerrank.sample.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingRequestDto {
    private Boolean freeShipping;
    private String mode;
    private Boolean localPickUp;
    private Integer estimatedDeliveryDays;
}
