package com.hackerrank.sample.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttributeRequestDto {
    @NotBlank
    private String id;

    @NotBlank
    private String name;

    @NotBlank
    private String value;
}
