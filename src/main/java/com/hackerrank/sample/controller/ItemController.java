package com.hackerrank.sample.controller;

import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import com.hackerrank.sample.service.ItemService;
import com.hackerrank.sample.service.impl.ItemServiceImpl;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;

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



    @GetMapping("/{id}")
    public ResponseEntity<ItemDetailResponseDto> getItemDetail(@NotNull @Positive(message = "Id no puede ser nulo.") @PathVariable Long id, WebRequest request) {
        log.info("GET /api/items/{}", id);
        ItemDetailResponseDto Response = itemService.getItemById(id);

        // Generar ETag desde la versión
        String eTag = String.format("\"%d\"", Response.getVersion());

        // Verificar si el cliente tiene la versión actual
        if (request.checkNotModified(eTag)) {
            return null; // Spring retorna 304 Not Modified
        }

        return ResponseEntity.ok()
                .eTag(eTag) //Cache por versión
                .cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES))  //Cache HTTP
                .body(Response);
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<ItemDto>> getSellerItems(@NotNull @Positive(message = "Id no puede ser nulo.") @PathVariable Long sellerId) {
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

}
