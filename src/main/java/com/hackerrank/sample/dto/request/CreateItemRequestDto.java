package com.hackerrank.sample.dto.request;

import com.hackerrank.sample.dto.CategoryDto;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateItemRequestDto {

    @NotBlank(message = "Title is required")
    @Size(min = 10, max = 200)
    private String title;

    @Size(max = 5000)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01")
    private BigDecimal price;

    @NotNull
    @Min(0)
    private Integer availableQuantity;

    @NotNull
    private String condition;

    @NotBlank(message = "category is required")
    @NotBlank
    private CategoryDto category;

    @NotBlank(message = "User ID is required")
    private String sellerUserId;

    private List<String> pictureUrls;

    private List<AttributeRequestDto> attributes;

    private ShippingRequestDto shipping;

}
