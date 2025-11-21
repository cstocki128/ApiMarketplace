package com.hackerrank.sample.dto;

import com.hackerrank.sample.model.AttributeValue;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AttributeDto {
    private String attributeId;
    private String name;
    private String value;
    private String valueId;
    private List<AttributeValue> values;
}
