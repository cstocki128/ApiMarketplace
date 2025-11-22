package com.hackerrank.sample.service.impl;


import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import com.hackerrank.sample.exception.ItemNotFoundException;
import com.hackerrank.sample.exception.UserNotFoundException;
import com.hackerrank.sample.exception.ValidationException;
import com.hackerrank.sample.mapper.ItemMapper;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;
import com.hackerrank.sample.repository.UserRepository;
import com.hackerrank.sample.exception.ServiceUnavailableException;

import com.hackerrank.sample.service.ItemService;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.micrometer.tracing.annotation.NewSpan;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;  // ← MapStruct lo genera automáticamente

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "items", key = "#itemId") //Se agrega Cache personalizado
    @CircuitBreaker(name = "items")
    @Retry(name = "items")
    @NewSpan("getItemById-Service")
    public ItemDetailResponseDto getItemById(Long itemId) {
        log.info("Fetching item detail for id: {}", itemId); //Info para verificar si esta accediendo a BD o usa cache
            Item item = itemRepository.findById(itemId)
                    .orElseThrow(() -> new ItemNotFoundException("Item not found: " + itemId));
            return itemMapper.toDetailResponse(item);
    }

    @Override
    @Transactional(readOnly = true) //Como es consulta sin filtros se hace cache por página
    @Cacheable(value = "itemsList", key = "#page + '_' + #size + '_' + #sortBy")
    @CircuitBreaker(name = "items")
    @Retry(name = "items")
    @Bulkhead(name = "getAllItems")
    @NewSpan("getAllItems-Service")
    public Page<ItemDto> getAllItems(int page, int size, String sortBy) {
        log.info("Fetching all items"); //Info para verificar si esta accediendo a BD o usa cache
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
            Page<Item> itemsPage = itemRepository.findAll(pageable);
            return itemsPage.map(itemMapper::toItemDto);
    }


    @Transactional(readOnly = true)
    @Cacheable(value = "itemsList", key = "#sellerId") //Se agrega Cache personalizado
    @CircuitBreaker(name = "items")
    @Retry(name = "items")
    @NewSpan("getSellerItems-Service")
    public List<ItemDto> getSellerItems(Long sellerId) {
        log.info("Fetching items for seller: {}", sellerId); //Info para verificar si esta accediendo a BD o usa cache
            List<Item> items = itemRepository.findBySellerId(sellerId);
            if (items.isEmpty())  throw new UserNotFoundException("User Not Found " + sellerId);
            return items.stream()
                    .map(itemMapper::toItemDto)
                    .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "itemsList", key = "{#min, #max}" ) //Se agrega Cache personalizado
    @CircuitBreaker(name = "items")
    @Retry(name = "items")
    @NewSpan("getItemsByPriceRange-Service")
    public List<ItemDto> getItemsByPriceRange(BigDecimal min, BigDecimal max) {
        log.info("Fetching items between price: {} and {}", min , max); //Info para verificar si esta accediendo a BD o usa cache
        if (min.compareTo(max) > 0 ) { //Se paso esta verificación al service para que tenga en cuenta la resiliencia.
            throw new ValidationException("The minimum field cannot be less than the maximum field");
        }

            return itemRepository.findByPriceBetween(min, max).stream()
                    .map(itemMapper::toItemDto)
                    .collect(Collectors.toList());
    }

    //Se quito los fallback porque no generaban el comportamiento esperado
//    //fallback
//    private ItemDetailResponseDto getItemFallback(Long id, Exception e) {
//        log.error("🔴 Fallback activado para item {}: {}", id, e.getMessage());
//
////        // Si es UserNotFoundException, re-lanzarla (no es fallo del sistema)
////        if (e instanceof ItemNotFoundException) {
////            throw (ItemNotFoundException) e;
////        }
//
//        throw new ServiceUnavailableException(
//                "Servicio temporalmente no disponible. Intente más tarde."
//        );
//    }
//
//    // Fallback
//    private Page<ItemDto> getAllItemsFallback(int page, int size, String sortBy, Exception e) {
//        log.error("🔴 Fallback getAllItems - page: {}, error: {}", page, e.getMessage());
//        throw new ServiceUnavailableException(
//                "Servicio temporalmente no disponible. Intente más tarde.");
//    }
//
//    // Fallback
//    private List<ItemDto> getSellerItemsFallback(Long sellerId, Exception e) {
//        log.error("🔴 Fallback getSellerItems - seller: {}, error: {}",
//                sellerId, e.getMessage());
//
//        // Si es UserNotFoundException, re-lanzarla (no es fallo del sistema)
//        if (e instanceof UserNotFoundException) {
//            throw (UserNotFoundException) e;
//        }
//
//        // Para otros errores, retornar lista vacía o lanzar ServiceUnavailable
//        throw new ServiceUnavailableException("Servicio temporalmente no disponible. Intente más tarde.");
//    }
//
//    // Fallback
//    private List<ItemDto> getItemsByPriceRangeFallback(BigDecimal min, BigDecimal max, Exception e) {
//        log.error("🔴 Fallback getItemsByPriceRangeFallback - min: {}, max: {},  error: {}",
//                min,max, e.getMessage());
//
//        // Para otros errores, retornar lista vacía o lanzar ServiceUnavailable
//        throw new ServiceUnavailableException("Servicio temporalmente no disponible. Intente más tarde.");
//    }


}
