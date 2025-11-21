package com.hackerrank.sample.service.impl;


import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import com.hackerrank.sample.exception.ItemNotFoundException;
import com.hackerrank.sample.exception.UserNotFoundException;
import com.hackerrank.sample.mapper.ItemMapper;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;
import com.hackerrank.sample.repository.UserRepository;

import com.hackerrank.sample.service.ItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final ItemMapper itemMapper;  // ← MapStruct lo genera automáticamente

    @Override
    @Transactional(readOnly = true)
    public ItemDetailResponseDto getItemById(Long itemId) {
        log.info("Fetching item detail for id: {}", itemId);

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException("Item not found: " + itemId));

        return itemMapper.toDetailResponse(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemDto> getAllItems() {
        log.info("Fetching all items detail");

        List<Item> itemList = itemRepository.findAll();

        return itemList.stream()
                .map(itemMapper::toItemDto)
                .collect(Collectors.toList());

    }


    @Transactional(readOnly = true)
    public List<ItemDto> getSellerItems(Long sellerId) {
        log.info("Fetching items for seller: {}", sellerId);

        List<Item> items = itemRepository.findBySellerId(sellerId);

        if (items.isEmpty())  throw new UserNotFoundException("User Not Found " + sellerId);

        return items.stream()
                .map(itemMapper::toItemDto)
                .collect(Collectors.toList());
    }
}
