package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.concurrent.CompletableFuture;

//Interface de display items
public interface ItemService {

    ItemDetailResponseDto getItemById(Long id);

    Page<ItemDto> getAllItems(int page, int size, String sortBy);
}
