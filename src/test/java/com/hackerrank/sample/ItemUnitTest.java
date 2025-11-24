package com.hackerrank.sample;

import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import com.hackerrank.sample.exception.ItemNotFoundException;
import com.hackerrank.sample.exception.UserNotFoundException;
import com.hackerrank.sample.exception.ValidationException;
import com.hackerrank.sample.mapper.ItemMapper;
import com.hackerrank.sample.model.*;
import com.hackerrank.sample.repository.ItemRepository;
import com.hackerrank.sample.service.impl.ItemServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para ItemServiceImpl.
 * Estos tests verifican la lógica de negocio del servicio de items
 * usando mocks para las dependencias externas.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ItemServiceImpl Unit Tests")
class ItemUnitTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemServiceImpl itemService;

    private Item testItem;
    private User testSeller;
    private Category testCategory;
    private ItemDetailResponseDto testDetailResponseDto;
    private ItemDto testItemDto;

    @BeforeEach
    void setUp() {
        // Configurar datos de prueba
        testSeller = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@email.com")
                .firstName("John")
                .lastName("Doe")
                .password("password")
                .role("USER")
                .version(0L)
                .build();

        testCategory = Category.builder()
                .id(1L)
                .name("Electrónica")
                .path("Electrónica > Celulares")
                .build();

        testItem = Item.builder()
                .id(1L)
                .title("Samsung Galaxy S23")
                .description("Smartphone de alta gama")
                .price(new BigDecimal("1199.99"))
                .condition(ItemCondition.NEW)
                .status(ItemStatus.ACTIVE)
                .category(testCategory)
                .seller(testSeller)
                .availableQuantity(10)
                .version(0L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .shipping(Shipping.builder()
                        .freeShipping(true)
                        .mode("me2")
                        .localPickUp("true")
                        .estimatedDeliveryDays(3)
                        .build())
                .pictures(new ArrayList<>())
                .attributes(new ArrayList<>())
                .reviews(new ArrayList<>())
                .build();

        testDetailResponseDto = ItemDetailResponseDto.builder()
                .id(1L)
                .title("Samsung Galaxy S23")
                .description("Smartphone de alta gama")
                .price(new BigDecimal("1199.99"))
                .condition("NEW")
                .status("ACTIVE")
                .availableQuantity(10)
                .version(0L)
                .build();

        testItemDto = ItemDto.builder()
                .id(1L)
                .title("Samsung Galaxy S23")
                .price(new BigDecimal("1199.99"))
                .condition(ItemCondition.NEW)
                .status(ItemStatus.ACTIVE)
                .version(0L)
                .build();
    }

    // ==================== Tests para getItemById ====================
    @Nested
    @DisplayName("getItemById Tests")
    class GetItemByIdTests {

        @Test
        @DisplayName("Debe retornar el detalle del item cuando existe")
        void getItemById_WhenItemExists_ShouldReturnItemDetail() {
            // Arrange
            when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
            when(itemMapper.toDetailResponse(testItem)).thenReturn(testDetailResponseDto);

            // Act
            ItemDetailResponseDto result = itemService.getItemById(1L);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Samsung Galaxy S23");
            assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("1199.99"));

            verify(itemRepository, times(1)).findById(1L);
            verify(itemMapper, times(1)).toDetailResponse(testItem);
        }

        @Test
        @DisplayName("Debe lanzar ItemNotFoundException cuando el item no existe")
        void getItemById_WhenItemNotExists_ShouldThrowItemNotFoundException() {
            // Arrange
            when(itemRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> itemService.getItemById(999L))
                    .isInstanceOf(ItemNotFoundException.class)
                    .hasMessageContaining("Item not found: 999");

            verify(itemRepository, times(1)).findById(999L);
            verify(itemMapper, never()).toDetailResponse(any());
        }

        @ParameterizedTest
        @ValueSource(longs = {1L, 2L, 10L, 100L, Long.MAX_VALUE})
        @DisplayName("Debe buscar item con diferentes IDs válidos")
        void getItemById_WithVariousValidIds_ShouldSearchCorrectly(Long itemId) {
            // Arrange
            Item item = Item.builder().id(itemId).title("Test Item").build();
            ItemDetailResponseDto responseDto = ItemDetailResponseDto.builder()
                    .id(itemId)
                    .title("Test Item")
                    .build();

            when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
            when(itemMapper.toDetailResponse(item)).thenReturn(responseDto);

            // Act
            ItemDetailResponseDto result = itemService.getItemById(itemId);

            // Assert
            assertThat(result.getId()).isEqualTo(itemId);
            verify(itemRepository).findById(itemId);
        }
    }

    // ==================== Tests para getAllItems ====================
    @Nested
    @DisplayName("getAllItems Tests")
    class GetAllItemsTests {

        @Test
        @DisplayName("Debe retornar página de items con paginación correcta")
        void getAllItems_WithValidPagination_ShouldReturnPageOfItems() {
            // Arrange
            int page = 0;
            int size = 10;
            String sortBy = "Id";

            List<Item> items = List.of(testItem);
            Page<Item> itemPage = new PageImpl<>(items, PageRequest.of(page, size, Sort.by(sortBy)), 1);

            when(itemRepository.findAll(any(Pageable.class))).thenReturn(itemPage);
            when(itemMapper.toItemDto(testItem)).thenReturn(testItemDto);

            // Act
            Page<ItemDto> result = itemService.getAllItems(page, size, sortBy);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getNumber()).isEqualTo(page);

            verify(itemRepository, times(1)).findAll(any(Pageable.class));
        }

        @Test
        @DisplayName("Debe retornar página vacía cuando no hay items")
        void getAllItems_WhenNoItems_ShouldReturnEmptyPage() {
            // Arrange
            Page<Item> emptyPage = new PageImpl<>(Collections.emptyList());
            when(itemRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

            // Act
            Page<ItemDto> result = itemService.getAllItems(0, 10, "Id");

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();
        }


        @Test
        @DisplayName("Debe manejar múltiples items correctamente")
        void getAllItems_WithMultipleItems_ShouldMapAllItems() {
            // Arrange
            Item item2 = Item.builder().id(2L).title("iPhone 14").build();
            Item item3 = Item.builder().id(3L).title("MacBook Pro").build();

            List<Item> items = List.of(testItem, item2, item3);
            Page<Item> itemPage = new PageImpl<>(items);

            ItemDto dto2 = ItemDto.builder().id(2L).title("iPhone 14").build();
            ItemDto dto3 = ItemDto.builder().id(3L).title("MacBook Pro").build();

            when(itemRepository.findAll(any(Pageable.class))).thenReturn(itemPage);
            when(itemMapper.toItemDto(testItem)).thenReturn(testItemDto);
            when(itemMapper.toItemDto(item2)).thenReturn(dto2);
            when(itemMapper.toItemDto(item3)).thenReturn(dto3);

            // Act
            Page<ItemDto> result = itemService.getAllItems(0, 10, "Id");

            // Assert
            assertThat(result.getContent()).hasSize(3);
            verify(itemMapper, times(3)).toItemDto(any(Item.class));
        }
    }

    // ==================== Tests para getSellerItems ====================
    @Nested
    @DisplayName("getSellerItems Tests")
    class GetSellerItemsTests {

        @Test
        @DisplayName("Debe retornar items del vendedor cuando existen")
        void getSellerItems_WhenItemsExist_ShouldReturnSellerItems() {
            // Arrange
            Long sellerId = 1L;
            List<Item> sellerItems = List.of(testItem);

            when(itemRepository.findBySellerId(sellerId)).thenReturn(sellerItems);
            when(itemMapper.toItemDto(testItem)).thenReturn(testItemDto);

            // Act
            List<ItemDto> result = itemService.getSellerItems(sellerId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getId()).isEqualTo(1L);

            verify(itemRepository, times(1)).findBySellerId(sellerId);
            verify(itemMapper, times(1)).toItemDto(testItem);
        }

        @Test
        @DisplayName("Debe lanzar UserNotFoundException cuando el vendedor no tiene items")
        void getSellerItems_WhenNoItems_ShouldThrowUserNotFoundException() {
            // Arrange
            Long sellerId = 999L;
            when(itemRepository.findBySellerId(sellerId)).thenReturn(Collections.emptyList());

            // Act & Assert
            assertThatThrownBy(() -> itemService.getSellerItems(sellerId))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining("User Not Found 999");

            verify(itemRepository, times(1)).findBySellerId(sellerId);
            verify(itemMapper, never()).toItemDto(any());
        }

        @Test
        @DisplayName("Debe retornar múltiples items del mismo vendedor")
        void getSellerItems_WithMultipleItems_ShouldReturnAll() {
            // Arrange
            Long sellerId = 1L;
            Item item2 = Item.builder().id(2L).title("Otro producto").seller(testSeller).build();
            List<Item> sellerItems = List.of(testItem, item2);

            ItemDto dto2 = ItemDto.builder().id(2L).title("Otro producto").build();

            when(itemRepository.findBySellerId(sellerId)).thenReturn(sellerItems);
            when(itemMapper.toItemDto(testItem)).thenReturn(testItemDto);
            when(itemMapper.toItemDto(item2)).thenReturn(dto2);

            // Act
            List<ItemDto> result = itemService.getSellerItems(sellerId);

            // Assert
            assertThat(result).hasSize(2);
            verify(itemMapper, times(2)).toItemDto(any(Item.class));
        }
    }

    // ==================== Tests para getItemsByPriceRange ====================
    @Nested
    @DisplayName("getItemsByPriceRange Tests")
    class GetItemsByPriceRangeTests {

        @Test
        @DisplayName("Debe retornar items dentro del rango de precios")
        void getItemsByPriceRange_WithValidRange_ShouldReturnItems() {
            // Arrange
            BigDecimal min = new BigDecimal("100");
            BigDecimal max = new BigDecimal("2000");
            List<Item> items = List.of(testItem);

            when(itemRepository.findByPriceBetween(min, max)).thenReturn(items);
            when(itemMapper.toItemDto(testItem)).thenReturn(testItemDto);

            // Act
            List<ItemDto> result = itemService.getItemsByPriceRange(min, max);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);

            verify(itemRepository, times(1)).findByPriceBetween(min, max);
        }

        @Test
        @DisplayName("Debe lanzar ValidationException cuando min > max")
        void getItemsByPriceRange_WhenMinGreaterThanMax_ShouldThrowValidationException() {
            // Arrange
            BigDecimal min = new BigDecimal("2000");
            BigDecimal max = new BigDecimal("100");

            // Act & Assert
            assertThatThrownBy(() -> itemService.getItemsByPriceRange(min, max))
                    .isInstanceOf(ValidationException.class)
                    .hasMessage("The minimum field cannot be less than the maximum field");

            verify(itemRepository, never()).findByPriceBetween(any(), any());
        }

        @Test
        @DisplayName("Debe permitir min igual a max")
        void getItemsByPriceRange_WhenMinEqualsMax_ShouldReturnItems() {
            // Arrange
            BigDecimal price = new BigDecimal("1199.99");
            List<Item> items = List.of(testItem);

            when(itemRepository.findByPriceBetween(price, price)).thenReturn(items);
            when(itemMapper.toItemDto(testItem)).thenReturn(testItemDto);

            // Act
            List<ItemDto> result = itemService.getItemsByPriceRange(price, price);

            // Assert
            assertThat(result).hasSize(1);
            verify(itemRepository).findByPriceBetween(price, price);
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando no hay items en el rango")
        void getItemsByPriceRange_WhenNoItemsInRange_ShouldReturnEmptyList() {
            // Arrange
            BigDecimal min = new BigDecimal("1");
            BigDecimal max = new BigDecimal("10");

            when(itemRepository.findByPriceBetween(min, max)).thenReturn(Collections.emptyList());

            // Act
            List<ItemDto> result = itemService.getItemsByPriceRange(min, max);

            // Assert
            assertThat(result).isEmpty();
        }

        @ParameterizedTest
        @CsvSource({
                "0, 100",
                "50, 500",
                "100, 1000",
                "1000, 10000",
                "0.01, 0.99"
        })
        @DisplayName("Debe buscar con diferentes rangos de precios válidos")
        void getItemsByPriceRange_WithVariousValidRanges_ShouldSearchCorrectly(String minStr, String maxStr) {
            // Arrange
            BigDecimal min = new BigDecimal(minStr);
            BigDecimal max = new BigDecimal(maxStr);

            when(itemRepository.findByPriceBetween(min, max)).thenReturn(Collections.emptyList());

            // Act
            List<ItemDto> result = itemService.getItemsByPriceRange(min, max);

            // Assert
            assertThat(result).isNotNull();
            verify(itemRepository).findByPriceBetween(min, max);
        }
    }

    // ==================== Tests de comportamiento adicionales ====================
    @Nested
    @DisplayName("Behavioral Tests")
    class BehavioralTests {

        @Test
        @DisplayName("El mapper no debe ser llamado si no hay items")
        void mapper_ShouldNotBeCalled_WhenNoItems() {
            // Arrange
            Page<Item> emptyPage = new PageImpl<>(Collections.emptyList());
            when(itemRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

            // Act
            itemService.getAllItems(0, 10, "Id");

            // Assert
            verify(itemMapper, never()).toItemDto(any(Item.class));
        }

        @Test
        @DisplayName("Repository debe ser llamado exactamente una vez por operación")
        void repository_ShouldBeCalledOnce_PerOperation() {
            // Arrange
            when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
            when(itemMapper.toDetailResponse(testItem)).thenReturn(testDetailResponseDto);

            // Act
            itemService.getItemById(1L);

            // Assert
            verify(itemRepository, times(1)).findById(anyLong());
        }
    }
}
