package com.hackerrank.sample.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SellerDto {
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private Long version;
}
