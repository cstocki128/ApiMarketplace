package com.hackerrank.sample;


import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import com.hackerrank.sample.exception.ItemNotFoundException;
import com.hackerrank.sample.exception.UserNotFoundException;
import com.hackerrank.sample.exception.ValidationException;
import com.hackerrank.sample.mapper.ItemMapper;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;
import com.hackerrank.sample.service.impl.ItemServiceImpl;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests de resiliencia para ItemServiceImpl
 * Prueban Circuit Breaker, Retry, Bulkhead y Cache
 */
@SpringBootTest
public class ItemResilienceTest {

    @Autowired
    private ItemServiceImpl itemService;

    @MockBean
    private ItemRepository itemRepository;

    @MockBean
    private ItemMapper itemMapper;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Autowired
    CacheManager cacheManager;

    private Item mockItem;
    private ItemDetailResponseDto mockDetailDto;
    private ItemDto mockItemDto;


    @BeforeEach
    void setUp() {
        // Reset circuit breaker antes de cada test
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("items");
        circuitBreaker.reset();

        //Se limpia Cache antes de cada prueba
        cacheManager.getCacheNames().forEach(name -> {
            Cache cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear(); // ← limpia ese cache
            }
        });

        // Setup mock objects
        mockItem = new Item();
        mockItem.setId(1L);
        mockItem.setTitle("Test Item");
        mockItem.setPrice(BigDecimal.valueOf(100));

        mockDetailDto = ItemDetailResponseDto.builder()
                .id(1L)
                .title("Test Item")
                .price(BigDecimal.valueOf(100))
                .build();

        mockItemDto = ItemDto.builder()
                .id(1L)
                .title("Test Item")
                .price(BigDecimal.valueOf(100))
                .build();
    }

    // ===============================================
    // TESTS PARA getItemById
    // ===============================================

    @Test
    @DisplayName("getItemById - Debe retornar item exitosamente")
    void getItemById_Success() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(mockItem));
        when(itemMapper.toDetailResponse(mockItem)).thenReturn(mockDetailDto);

        // Act
        ItemDetailResponseDto result = itemService.getItemById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(itemRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("getItemById - Debe lanzar ItemNotFoundException cuando no existe")
    void getItemById_NotFound() {
        // Arrange
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> itemService.getItemById(999L))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessageContaining("Item not found: 999");

        // Verificar que NO se intentó reintentar (ignore-exceptions)
        verify(itemRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("getItemById - Retry debe reintentar 3 veces en DataAccessException")
    void getItemById_RetryOnDataAccessException() {
        // Arrange
        DataAccessException exception = mock(DataAccessException.class);
        when(itemRepository.findById(1L))
                .thenThrow(exception)
                .thenThrow(exception)
                .thenReturn(Optional.of(mockItem)); // Éxito en el 3er intento

        when(itemMapper.toDetailResponse(mockItem)).thenReturn(mockDetailDto);

        // Act
        ItemDetailResponseDto result = itemService.getItemById(1L);

        // Assert
        assertThat(result).isNotNull();
        // Debe haber intentado 3 veces (2 fallos + 1 éxito)
        verify(itemRepository, times(3)).findById(1L);
    }

    @Test
    @DisplayName("getItemById - Circuit Breaker debe abrirse después de múltiples fallos")
    void getItemById_CircuitBreakerOpensAfterFailures() {
        // Arrange
        DataAccessException exception = mock(DataAccessException.class);
        when(itemRepository.findById(anyLong())).thenThrow(exception);

        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("items");

        // Act - Generar suficientes fallos para abrir el circuit breaker
        // Necesitamos minimum-number-of-calls: 10 con failure-rate-threshold: 50
        for (int i = 0; i < 12; i++) {
            try {
                itemService.getItemById((long) i);
            } catch (Exception e) {
                // Esperado
            }
        }

        // Assert
        assertThat(circuitBreaker.getState())
                .isIn(CircuitBreaker.State.OPEN, CircuitBreaker.State.HALF_OPEN);
    }

    @Test
    @DisplayName("getItemById - Cache debe evitar llamadas repetidas a BD")
    void getItemById_CacheWorks() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(mockItem));
        when(itemMapper.toDetailResponse(mockItem)).thenReturn(mockDetailDto);

        // Act - Primera llamada
        ItemDetailResponseDto result1 = itemService.getItemById(1L);
        // Segunda llamada (debería venir del cache)
        ItemDetailResponseDto result2 = itemService.getItemById(1L);

        // Assert
        assertThat(result1).isEqualTo(result2);
        // Solo debe haber consultado la BD una vez (cache funciona)
        verify(itemRepository, times(1)).findById(1L);
    }

    // ===============================================
    // TESTS PARA getAllItems
    // ===============================================

    @Test
    @DisplayName("getAllItems - Debe retornar página de items exitosamente")
    void getAllItems_Success() {
        // Arrange
        List<Item> items = List.of(mockItem);
        Page<Item> itemsPage = new PageImpl<>(items, PageRequest.of(0, 20), 1);

        when(itemRepository.findAll(any(Pageable.class))).thenReturn(itemsPage);
        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        Page<ItemDto> result = itemService.getAllItems(0, 20, "id");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(itemRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("getAllItems - Retry debe reintentar en DataAccessException")
    void getAllItems_RetryOnDataAccessException() {
        // Arrange
        DataAccessException exception = mock(DataAccessException.class);
        Page<Item> itemsPage = new PageImpl<>(List.of(mockItem));

        when(itemRepository.findAll(any(Pageable.class)))
                .thenThrow(exception)
                .thenThrow(exception)
                .thenReturn(itemsPage);

        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        Page<ItemDto> result = itemService.getAllItems(0, 20, "id");

        // Assert
        assertThat(result).isNotNull();
        verify(itemRepository, times(3)).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("getAllItems - Cache debe evitar llamadas repetidas para misma página")
    void getAllItems_CacheWorks() {
        // Arrange
        Page<Item> itemsPage = new PageImpl<>(List.of(mockItem));
        when(itemRepository.findAll(any(Pageable.class))).thenReturn(itemsPage);
        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        Page<ItemDto> result1 = itemService.getAllItems(0, 20, "id");
        Page<ItemDto> result2 = itemService.getAllItems(0, 20, "id");

        // Assert
        assertThat(result1.getContent()).isEqualTo(result2.getContent());
        // Solo debe consultar BD una vez
        verify(itemRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("getAllItems - Bulkhead debe limitar llamadas concurrentes")
    void getAllItems_BulkheadLimitsAccess() {
        // Arrange
        Page<Item> itemsPage = new PageImpl<>(List.of(mockItem));
        when(itemRepository.findAll(any(Pageable.class))).thenReturn(itemsPage);
        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act - Hacer múltiples llamadas
        // Bulkhead configurado para max-concurrent-calls: 100
        // Este test verifica que no lance excepción
        for (int i = 0; i < 50; i++) {
            itemService.getAllItems(i, 20, "id");
        }

        // Assert
        // Si bulkhead funcionara con límite bajo, algunas llamadas fallarían
        // Con 100 concurrent calls, todas deberían pasar
        verify(itemRepository, atLeast(50)).findAll(any(Pageable.class));
    }

    // ===============================================
    // TESTS PARA getSellerItems
    // ===============================================

    @Test
    @DisplayName("getSellerItems - Debe retornar items del vendedor exitosamente")
    void getSellerItems_Success() {
        // Arrange
        List<Item> items = List.of(mockItem);
        when(itemRepository.findBySellerId(1L)).thenReturn(items);
        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        List<ItemDto> result = itemService.getSellerItems(1L);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        verify(itemRepository, times(1)).findBySellerId(1L);
    }

    @Test
    @DisplayName("getSellerItems - Debe lanzar UserNotFoundException cuando no hay items")
    void getSellerItems_UserNotFound() {
        // Arrange
        when(itemRepository.findBySellerId(999L)).thenReturn(Collections.emptyList());

        // Act & Assert
        assertThatThrownBy(() -> itemService.getSellerItems(999L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User Not Found 999");

        // NO debe reintentar (ignore-exceptions)
        verify(itemRepository, times(1)).findBySellerId(999L);
    }

    @Test
    @DisplayName("getSellerItems - Retry debe reintentar en DataAccessException")
    void getSellerItems_RetryOnDataAccessException() {
        // Arrange
        DataAccessException exception = mock(DataAccessException.class);
        List<Item> items = List.of(mockItem);

        when(itemRepository.findBySellerId(1L))
                .thenThrow(exception)
                .thenReturn(items);

        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        List<ItemDto> result = itemService.getSellerItems(1L);

        // Assert
        assertThat(result).isNotEmpty();
        verify(itemRepository, times(2)).findBySellerId(1L);
    }

    @Test
    @DisplayName("getSellerItems - Cache debe evitar llamadas repetidas")
    void getSellerItems_CacheWorks() {
        // Arrange
        List<Item> items = List.of(mockItem);
        when(itemRepository.findBySellerId(1L)).thenReturn(items);
        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        List<ItemDto> result1 = itemService.getSellerItems(1L);
        List<ItemDto> result2 = itemService.getSellerItems(1L);

        // Assert
        assertThat(result1).isEqualTo(result2);
        verify(itemRepository, times(1)).findBySellerId(1L);
    }

    // ===============================================
    // TESTS PARA getItemsByPriceRange
    // ===============================================

    @Test
    @DisplayName("getItemsByPriceRange - Debe retornar items en el rango de precio")
    void getItemsByPriceRange_Success() {
        // Arrange
        BigDecimal min = BigDecimal.valueOf(50);
        BigDecimal max = BigDecimal.valueOf(150);
        List<Item> items = List.of(mockItem);

        when(itemRepository.findByPriceBetween(min, max)).thenReturn(items);
        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        List<ItemDto> result = itemService.getItemsByPriceRange(min, max);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        verify(itemRepository, times(1)).findByPriceBetween(min, max);
    }

    @Test
    @DisplayName("getItemsByPriceRange - Debe lanzar ValidationException si min > max")
    void getItemsByPriceRange_ValidationException() {
        // Arrange
        BigDecimal min = BigDecimal.valueOf(150);
        BigDecimal max = BigDecimal.valueOf(50);

        // Act & Assert
        assertThatThrownBy(() -> itemService.getItemsByPriceRange(min, max))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("minimum field cannot be less than the maximum field");

        // NO debe consultar BD ni reintentar
        verify(itemRepository, never()).findByPriceBetween(any(), any());
    }

    @Test
    @DisplayName("getItemsByPriceRange - Retry debe reintentar en DataAccessException")
    void getItemsByPriceRange_RetryOnDataAccessException() {
        // Arrange
        BigDecimal min = BigDecimal.valueOf(50);
        BigDecimal max = BigDecimal.valueOf(150);
        DataAccessException exception = mock(DataAccessException.class);
        List<Item> items = List.of(mockItem);

        when(itemRepository.findByPriceBetween(min, max))
                .thenThrow(exception)
                .thenReturn(items);

        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        List<ItemDto> result = itemService.getItemsByPriceRange(min, max);

        // Assert
        assertThat(result).isNotEmpty();
        verify(itemRepository, times(2)).findByPriceBetween(min, max);
    }

    @Test
    @DisplayName("getItemsByPriceRange - Cache debe evitar llamadas repetidas")
    void getItemsByPriceRange_CacheWorks() {
        // Arrange
        BigDecimal min = BigDecimal.valueOf(50);
        BigDecimal max = BigDecimal.valueOf(150);
        List<Item> items = List.of(mockItem);

        when(itemRepository.findByPriceBetween(min, max)).thenReturn(items);
        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        List<ItemDto> result1 = itemService.getItemsByPriceRange(min, max);
        List<ItemDto> result2 = itemService.getItemsByPriceRange(min, max);

        // Assert
        assertThat(result1).isEqualTo(result2);
        verify(itemRepository, times(1)).findByPriceBetween(min, max);
    }

    // ===============================================
    // TESTS DE INTEGRACIÓN DE RESILIENCIA
    // ===============================================

    @Test
    @DisplayName("Circuit Breaker - Debe compartirse entre diferentes métodos")
    void circuitBreaker_SharedAcrossMethods() {
        // Arrange
        DataAccessException exception = mock(DataAccessException.class);
        when(itemRepository.findById(anyLong())).thenThrow(exception);
        when(itemRepository.findBySellerId(anyLong())).thenThrow(exception);

        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("items");

        // Act - Generar fallos en diferentes métodos
        for (int i = 0; i < 6; i++) {
            try { itemService.getItemById((long) i); } catch (Exception e) { }
            try { itemService.getSellerItems((long) i); } catch (Exception e) { }
        }


        //Verifica que esté en estado OPEN
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        // El circuit breaker debe compartirse, por lo tanto, debería generarse 10 errores
        // 10 errores (ya que esta seteado como minimo para verificar errores)
        assertThat(circuitBreaker.getMetrics().getNumberOfFailedCalls()).isEqualTo(10);
    }

    @Test
    @DisplayName("Retry - NO debe reintentar excepciones de negocio")
    void retry_IgnoresBusinessExceptions() {
        // Arrange
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());
        when(itemRepository.findBySellerId(999L)).thenReturn(Collections.emptyList());

        // Act & Assert - ItemNotFoundException
        assertThatThrownBy(() -> itemService.getItemById(999L))
                .isInstanceOf(ItemNotFoundException.class);
        verify(itemRepository, times(1)).findById(999L); // Solo 1 intento

        // Act & Assert - UserNotFoundException
        assertThatThrownBy(() -> itemService.getSellerItems(999L))
                .isInstanceOf(UserNotFoundException.class);
        verify(itemRepository, times(1)).findBySellerId(999L); // Solo 1 intento
    }

    @Test
    @DisplayName("Cache - Debe usar claves diferentes para diferentes parámetros")
    void cache_DifferentKeysForDifferentParams() {
        // Arrange
        List<Item> items1 = List.of(mockItem);
        List<Item> items2 = List.of(mockItem, mockItem);

        when(itemRepository.findBySellerId(1L)).thenReturn(items1);
        when(itemRepository.findBySellerId(2L)).thenReturn(items2);
        when(itemMapper.toItemDto(any(Item.class))).thenReturn(mockItemDto);

        // Act
        List<ItemDto> result1 = itemService.getSellerItems(1L);
        List<ItemDto> result2 = itemService.getSellerItems(2L);
        List<ItemDto> result1Again = itemService.getSellerItems(1L);

        // Assert
        assertThat(result1).hasSize(1);
        assertThat(result2).hasSize(2);

        // Verificar que usó cache para la misma clave
        verify(itemRepository, times(1)).findBySellerId(1L); // Una vez (cache hit segunda vez)
        verify(itemRepository, times(1)).findBySellerId(2L);
    }
}
