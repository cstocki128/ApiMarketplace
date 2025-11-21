package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;

import java.util.List;

//Interface de display items
public interface ItemService {

    ItemDetailResponseDto getItemById(Long id);

    List<ItemDto> getAllItems();
}
