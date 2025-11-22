package com.hackerrank.sample.controller;

import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import com.hackerrank.sample.exception.GlobalExceptionHandler;
import com.hackerrank.sample.exception.ValidationException;
import com.hackerrank.sample.service.ItemService;
import com.hackerrank.sample.service.impl.ItemServiceImpl;
import io.micrometer.tracing.Tracer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import io.micrometer.tracing.Span;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/items")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}") //CORS policy
@Slf4j
@Validated
@Tag(name = "Items", description = "Información de Items")
public class ItemController {

    private final ItemServiceImpl itemService;
    private final Tracer tracer;


    @Operation(
            summary = "Obtener item",
            description = "Retorna el detalle de item",
            tags = {"Items"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Detalle de item obtenido exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemDetailResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de datos",
                    content = @Content(
                            mediaType = "application/json"
                    )
            )
    })
    @PreAuthorize("isAuthenticated()") //Seguridad
    @GetMapping("/{id}")
    public ResponseEntity<ItemDetailResponseDto> getItemDetail(
            @Parameter(description = "Id de items (Obligatorio)", example = "0")
            @NotNull @Positive(message = "Id cannot be null.") @PathVariable Long id, WebRequest request) {

        Span span = tracer.nextSpan().name("getItemDetail-controller").start(); //Span personalizado

        try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
            log.info("GET /api/items/{}", id);

            // Sub-span para cargar el item
            Span sub = tracer.nextSpan().name("db-load-item").start();
            ItemDetailResponseDto response;
            try (Tracer.SpanInScope ws2 = tracer.withSpan(sub)) {
                response = itemService.getItemById(id);
            } finally {
                sub.end();
            }

            // Generar ETag desde la versión
            String eTag = String.format("\"%d\"", response.getVersion());

            // Verificar si el cliente tiene la versión actual
            if (request.checkNotModified(eTag)) {
                return null; // Spring retorna 304 Not Modified
            }

            return ResponseEntity.ok()
                    .eTag(eTag) //Cache por versión
                    .cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES))  //Cache HTTP
                    .body(response);
        } finally {
            span.end();
        }
    }


    @Operation(
            summary = "Obtener items por vendedor",
            description = "Retorna una lista de items por vendedor",
            tags = {"Items"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de items obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de datos",
                    content = @Content(
                            mediaType = "application/json"
//                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PreAuthorize("isAuthenticated()") //Seguridad
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<ItemDto>> getSellerItems(
            @Parameter(description = "Id de vendedor (Obligatorio)", example = "0")
            @NotNull @Positive(message = "Id cannot be null.") @PathVariable Long sellerId) {

        log.info("GET /api/items/seller/{}", sellerId);
        List<ItemDto> response = itemService.getSellerItems(sellerId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(2, TimeUnit.MINUTES))  //Cache HTTP
                .body(response);
    }


    @Operation(
            summary = "Obtener todos los items",
            description = "Retorna una lista paginada de todos los items disponibles",
            tags = {"Items"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de items obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetros de paginación inválidos",
                    content = @Content(
                            mediaType = "application/json"
//                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PreAuthorize("isAuthenticated()") //Seguridad
    @GetMapping("") //Se implementa paginación ya que se trata de un endpoint sin filtros.
    public ResponseEntity<Page<ItemDto>> getItems(
            @Parameter(description = "Nro de página (default = 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de registros (default = 20)", example = "20")
            @RequestParam(defaultValue = "20") int size, //Valores por default para no traer todo.
            @Parameter(description = "Ordenado por (default = Id)", example = "Id")
            @RequestParam(defaultValue = "id") String sortBy) {
        log.info("GET /api/items");
        Page<ItemDto> response = itemService.getAllItems(page, size, sortBy);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(2, TimeUnit.MINUTES))  //Cache HTTP
                .body(response);
    }


    @Operation(
            summary = "Obtener items por precio",
            description = "Retorna una lista de items por precio",
            tags = {"Items"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de items obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de datos",
                    content = @Content(
                            mediaType = "application/json"
//                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PreAuthorize("isAuthenticated()") //Seguridad
    @GetMapping("/price")
    public ResponseEntity<List<ItemDto>> getItemsByPriceBetween(
            @Parameter(description = "Precio mínimo(Obligatorio)", example = "0")
            @NotNull @Positive(message = "Id no puede ser nulo.") @RequestParam(required = true) int min,
            @Parameter(description = "Precio máximo(Obligatorio)", example = "0")
            @NotNull @Positive(message = "Id no puede ser nulo.") @RequestParam(required = true) int max
    ) {
        if (min > max) {
            throw new ValidationException("The minimum field cannot be less than the maximum field");
        }

        log.info("GET /api/items/price/?min=", min,"&max=", max);
        List<ItemDto> response = itemService.getItemsByPriceRange(BigDecimal.valueOf(min),BigDecimal.valueOf(max));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(2, TimeUnit.MINUTES))  //Cache HTTP
                .body(response);
    }

}
