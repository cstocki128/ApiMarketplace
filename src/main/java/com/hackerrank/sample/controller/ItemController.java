package com.hackerrank.sample.controller;

import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import com.hackerrank.sample.exception.GlobalExceptionHandler;
import com.hackerrank.sample.exception.ValidationException;
import com.hackerrank.sample.service.ItemService;
import com.hackerrank.sample.service.impl.ItemServiceImpl;
import io.micrometer.tracing.Tracer;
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
import org.springframework.validation.annotation.Validated;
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
@CrossOrigin(origins = "${app.cors.allowed-origins}") //Evitar CORS policy
@Slf4j
@Validated
public class ItemController {

    private final ItemServiceImpl itemService;
    private final Tracer tracer;


    @GetMapping("/{id}")
    public ResponseEntity<ItemDetailResponseDto> getItemDetail(@NotNull @Positive(message = "Id cannot be null.") @PathVariable Long id, WebRequest request) {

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

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<ItemDto>> getSellerItems(@NotNull @Positive(message = "Id cannot be null.") @PathVariable Long sellerId) {

        log.info("GET /api/items/seller/{}", sellerId);
        List<ItemDto> response = itemService.getSellerItems(sellerId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(2, TimeUnit.MINUTES))  //Cache HTTP
                .body(response);
    }

    @GetMapping("") //Se implementa paginación ya que se trata de un endpoint sin filtros.
    public ResponseEntity<Page<ItemDto>> getItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size, //Valores por default para no traer todo.
            @RequestParam(defaultValue = "id") String sortBy) {
        log.info("GET /api/items");
        Page<ItemDto> response = itemService.getAllItems(page, size, sortBy);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(2, TimeUnit.MINUTES))  //Cache HTTP
                .body(response);
    }


    @GetMapping("/price")
    public ResponseEntity<List<ItemDto>> getSellerItems(
            @NotNull @Positive(message = "Id no puede ser nulo.") @RequestParam(required = true) int min,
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
