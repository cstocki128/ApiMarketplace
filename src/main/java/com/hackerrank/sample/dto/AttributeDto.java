package com.hackerrank.sample.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AttributeDto {
    private String id;
    private String name;
    private String value;
    private String valueId;
}
