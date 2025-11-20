package com.hackerrank.sample.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shipping {
    private Boolean freeShipping;
    private String mode;
    private String localPickUp;
    private String storePickUp;
    private String logisticType;
    private List<String> methods;
    private String dimensions;
    private Integer estimatedDeliveryDays;
}
