package com.hackerrank.sample.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ErrorResponseDto {
    private String message;
    private String error;
    private Integer status;
    private LocalDateTime timestamp;
    private List<String> details;
}
