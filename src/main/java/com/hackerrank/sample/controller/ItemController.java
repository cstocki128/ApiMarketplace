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
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/items")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}")
@Slf4j
@Validated
public class ItemController {

    private final ItemServiceImpl itemService;

    @GetMapping("/{id}")
    public ResponseEntity<ItemDetailResponseDto> getItemDetail(@NotNull @Positive(message = "Id no puede ser nulo.") @PathVariable Long id) {
        log.info("GET /api/items/{}", id);
        ItemDetailResponseDto response = itemService.getItemById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<ItemDto>> getSellerItems(@NotNull @Positive(message = "Id no puede ser nulo.") @PathVariable Long sellerId) {
        log.info("GET /api/items/seller/{}", sellerId);
        List<ItemDto> response = itemService.getSellerItems(sellerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("")
    public ResponseEntity<List<ItemDto>> getItems() {
        log.info("GET /api/items");
        List<ItemDto> response = itemService.getAllItems();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("API is running");
    }
}
