package com.hackerrank.sample.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PictureDto {
    private Long id;
    private String url;
    private String secureUrl;
}
