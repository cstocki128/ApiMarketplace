package com.hackerrank.sample.dto.request;

import com.hackerrank.sample.dto.AttributeDto;
import com.hackerrank.sample.dto.CategoryDto;
import com.hackerrank.sample.dto.PictureDto;
import com.hackerrank.sample.dto.ShippingDto;
import com.hackerrank.sample.model.ItemCondition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateItemRequestDto {

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 10, max = 200, message = "El título debe tener entre 10 y 200 caracteres")
    private String title;

    @Size(max = 5000, message = "La descripción no puede exceder 5000 caracteres")
    private String description;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    @DecimalMax(value = "9999999.99", message = "El precio no puede exceder 9,999,999.99")
    private BigDecimal price;

    @NotNull(message = "La condición del producto es obligatoria")
    private ItemCondition condition;

    @NotNull(message = "La categoría es obligatoria")
    @Positive(message = "El ID de categoría debe ser positivo")
    private Long categoryId;

    @NotNull(message = "La cantidad disponible es obligatoria")
    @Min(value = 1, message = "Debe haber al menos 1 unidad disponible")
    @Max(value = 999999, message = "La cantidad no puede exceder 999,999 unidades")
    private Integer availableQuantity;

    @NotNull(message = "El ID del vendedor es obligatorio")
    @Positive(message = "El ID del vendedor debe ser positivo")
    private Long sellerId;

    @Valid
    private ShippingDto shipping;

    @Valid
    @Size(max = 12, message = "No se pueden agregar más de 12 imágenes")
    private List<PictureDto> pictures;

    @Valid
    @Size(max = 50, message = "No se pueden agregar más de 50 atributos")
    private List<AttributeDto> attributes;
}
