package com.hackerrank.sample.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateReviewRequestDto {
    @NotBlank(message = "Reviewer user ID is required")
    private String reviewerUserId;

    @NotBlank(message = "Item ID is required")
    private String itemId;

    @NotNull(message = "Rating is required")
    @Min(1)
    @Max(5)
    private Integer rating;

    @Size(max = 100)
    private String title;

    @Size(max = 2000)
    private String comment;
}
