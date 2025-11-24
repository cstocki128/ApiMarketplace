package com.hackerrank.sample;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.sample.config.security.JwtUtil;
import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import com.hackerrank.sample.repository.ItemRepository;
import com.hackerrank.sample.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de integración para ItemController usando MockMvc.
 *
 * Estos tests verifican el comportamiento completo del controlador
 * incluyendo:
 * - Serialización/deserialización JSON
 * - Validación de parámetros
 * - Autenticación (usando @WithMockUser y JWT)
 * - Respuestas HTTP correctas
 * - Headers (Cache-Control, ETag)
 * - Integración con el servicio y repositorio
 *
 * NOTA: Se usa webEnvironment = MOCK (por defecto) para evitar conflictos
 * con Spring Security y MockMvc.
 */
@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("ItemController MockMvc Integration Tests")
class ItemIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private String validToken;

    @BeforeEach
    void setUp() {
        // Token válido para usuario existente en import.sql
        validToken = "Bearer " + jwtUtil.generateToken("test");
    }

    // ==================================================================================
    // GET /api/v1/items/{id} - Obtener detalle de item
    // ==================================================================================
    @Nested
    @DisplayName("GET /api/v1/items/{id} - Obtener Item por ID")
    class GetItemByIdTests {

        @Test
        @Order(1)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar 200 OK con item existente")
        void shouldReturn200WhenItemExists() throws Exception {
            mockMvc.perform(get("/api/v1/items/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.title").isNotEmpty())
                    .andExpect(jsonPath("$.price").isNumber())
                    .andExpect(jsonPath("$.condition").isString())
                    .andExpect(jsonPath("$.status").isString());
        }

        @Test
        @Order(2)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe incluir todos los campos del ItemDetailResponseDto")
        void shouldIncludeAllFieldsInResponse() throws Exception {
            mockMvc.perform(get("/api/v1/items/1"))
                    .andExpect(status().isOk())
                    // Campos básicos
                    .andExpect(jsonPath("$.id").exists())
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.description").exists())
                    .andExpect(jsonPath("$.price").exists())
                    .andExpect(jsonPath("$.availableQuantity").exists())
                    .andExpect(jsonPath("$.condition").exists())
                    .andExpect(jsonPath("$.status").exists())
                    .andExpect(jsonPath("$.version").exists())
                    // Objetos anidados
                    .andExpect(jsonPath("$.seller").exists())
                    .andExpect(jsonPath("$.seller.username").exists())
                    .andExpect(jsonPath("$.seller.email").exists())
                    .andExpect(jsonPath("$.category").exists())
                    .andExpect(jsonPath("$.category.id").exists())
                    .andExpect(jsonPath("$.category.name").exists())
                    .andExpect(jsonPath("$.shipping").exists())
                    .andExpect(jsonPath("$.shipping.freeShipping").exists())
                    // Arrays
                    .andExpect(jsonPath("$.pictures").isArray())
                    .andExpect(jsonPath("$.attributes").isArray());
        }

        @Test
        @Order(3)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe incluir header ETag en la respuesta")
        void shouldIncludeETagHeader() throws Exception {
            MvcResult result = mockMvc.perform(get("/api/v1/items/1"))
                    .andExpect(status().isOk())
                    .andExpect(header().exists("ETag"))
                    .andReturn();

            String eTag = result.getResponse().getHeader("ETag");
            assertThat(eTag).isNotNull();
            assertThat(eTag).startsWith("\"");
            assertThat(eTag).endsWith("\"");
        }

        @Test
        @Order(4)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe incluir header Cache-Control con max-age")
        void shouldIncludeCacheControlHeader() throws Exception {
            mockMvc.perform(get("/api/v1/items/1"))
                    .andExpect(status().isOk())
                    .andExpect(header().exists("Cache-Control"))
                    .andExpect(header().string("Cache-Control", containsString("max-age=")));
        }

        @Test
        @Order(5)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("❌ Debe retornar 404 cuando item no existe")
        void shouldReturn404WhenItemNotExists() throws Exception {
            mockMvc.perform(get("/api/v1/items/99999"))
                    .andDo(print())
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("ITEM_NOT_FOUND"))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.message").value(containsString("99999")))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @Order(6)
        @DisplayName("❌ Debe retornar 403 sin autenticación")
        void shouldReturn403WithoutAuthentication() throws Exception {
            mockMvc.perform(get("/api/v1/items/1"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @Order(7)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("❌ Debe retornar 400 con ID negativo")
        void shouldReturn400WithNegativeId() throws Exception {
            mockMvc.perform(get("/api/v1/items/-1"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").exists());
        }

        @ParameterizedTest
        @ValueSource(longs = {1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L})
        @Order(8)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar items existentes para IDs 1-10")
        void shouldReturnExistingItemsForValidIds(Long itemId) throws Exception {
            mockMvc.perform(get("/api/v1/items/" + itemId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(itemId));
        }

        @Test
        @Order(9)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe deserializar correctamente el precio como BigDecimal")
        void shouldDeserializePriceCorrectly() throws Exception {
            MvcResult result = mockMvc.perform(get("/api/v1/items/1"))
                    .andExpect(status().isOk())
                    .andReturn();

            String json = result.getResponse().getContentAsString();
            ItemDetailResponseDto dto = objectMapper.readValue(json, ItemDetailResponseDto.class);

            assertThat(dto.getPrice()).isNotNull();
            assertThat(dto.getPrice()).isInstanceOf(BigDecimal.class);
            assertThat(dto.getPrice()).isPositive();
        }

        @Test
        @Order(10)
        @DisplayName("✅ Debe funcionar con token JWT válido en header")
        void shouldWorkWithValidJwtToken() throws Exception {
            mockMvc.perform(get("/api/v1/items/1")
                            .header("Authorization", validToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1));
        }

        @Test
        @Order(11)
        @DisplayName("❌ Debe fallar con token JWT inválido")
        void shouldFailWithInvalidJwtToken() throws Exception {
            mockMvc.perform(get("/api/v1/items/1")
                            .header("Authorization", "Bearer invalid.token.here"))
                    .andExpect(status().isForbidden());
        }
    }

    // ==================================================================================
    // GET /api/v1/items - Obtener todos los items (paginado)
    // ==================================================================================
    @Nested
    @DisplayName("GET /api/v1/items - Obtener Items Paginados")
    class GetAllItemsTests {

        @Test
        @Order(1)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar 200 OK con paginación por defecto")
        void shouldReturn200WithDefaultPagination() throws Exception {
            mockMvc.perform(get("/api/v1/items"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.totalElements").isNumber())
                    .andExpect(jsonPath("$.totalPages").isNumber())
                    .andExpect(jsonPath("$.number").value(0))
                    .andExpect(jsonPath("$.size").value(20));
        }

        @Test
        @Order(2)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe respetar parámetros de paginación custom")
        void shouldRespectCustomPaginationParams() throws Exception {
            mockMvc.perform(get("/api/v1/items")
                            .param("page", "0")
                            .param("size", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.number").value(0))
                    .andExpect(jsonPath("$.size").value(5))
                    .andExpect(jsonPath("$.content", hasSize(lessThanOrEqualTo(5))));
        }

        @Test
        @Order(3)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar estructura correcta de Page")
        void shouldReturnCorrectPageStructure() throws Exception {
            mockMvc.perform(get("/api/v1/items"))
                    .andExpect(status().isOk())
                    // Propiedades de Page
                    .andExpect(jsonPath("$.content").exists())
                    .andExpect(jsonPath("$.pageable").exists())
                    .andExpect(jsonPath("$.totalElements").exists())
                    .andExpect(jsonPath("$.totalPages").exists())
                    .andExpect(jsonPath("$.last").exists())
                    .andExpect(jsonPath("$.first").exists())
                    .andExpect(jsonPath("$.number").exists())
                    .andExpect(jsonPath("$.size").exists())
                    .andExpect(jsonPath("$.numberOfElements").exists())
                    .andExpect(jsonPath("$.empty").exists());
        }

        @Test
        @Order(4)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar estructura correcta de ItemDto en content")
        void shouldReturnCorrectItemDtoStructure() throws Exception {
            mockMvc.perform(get("/api/v1/items"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").exists())
                    .andExpect(jsonPath("$.content[0].title").exists())
                    .andExpect(jsonPath("$.content[0].price").exists())
                    .andExpect(jsonPath("$.content[0].condition").exists())
                    .andExpect(jsonPath("$.content[0].status").exists())
                    .andExpect(jsonPath("$.content[0].version").exists());
        }

        @Test
        @Order(5)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe incluir Cache-Control header")
        void shouldIncludeCacheControlHeader() throws Exception {
            mockMvc.perform(get("/api/v1/items"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Cache-Control", containsString("max-age=120")));
        }

        @ParameterizedTest
        @CsvSource({
                "0, 5",
                "0, 10",
                "0, 20",
                "1, 5"
        })
        @Order(6)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe manejar diferentes combinaciones de page y size")
        void shouldHandleDifferentPaginationCombinations(int page, int size) throws Exception {
            mockMvc.perform(get("/api/v1/items")
                            .param("page", String.valueOf(page))
                            .param("size", String.valueOf(size)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.number").value(page))
                    .andExpect(jsonPath("$.size").value(size));
        }

        @Test
        @Order(7)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar al menos 10 items (de import.sql)")
        void shouldReturnAtLeast10Items() throws Exception {
            mockMvc.perform(get("/api/v1/items")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(10)));
        }

        @Test
        @Order(8)
        @DisplayName("❌ Debe retornar 403 sin autenticación")
        void shouldReturn403WithoutAuth() throws Exception {
            mockMvc.perform(get("/api/v1/items"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @Order(9)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Primera página debe tener first=true")
        void firstPageShouldHaveFirstTrue() throws Exception {
            mockMvc.perform(get("/api/v1/items")
                            .param("page", "0"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.first").value(true));
        }
    }

    // ==================================================================================
    // GET /api/v1/items/seller/{sellerId} - Obtener items por vendedor
    // ==================================================================================
    @Nested
    @DisplayName("GET /api/v1/items/seller/{sellerId} - Obtener Items por Vendedor")
    class GetSellerItemsTests {

        @Test
        @Order(1)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar 200 OK con items del vendedor existente")
        void shouldReturn200WhenSellerHasItems() throws Exception {
            mockMvc.perform(get("/api/v1/items/seller/1"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        }

        @Test
        @Order(2)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar estructura correcta de ItemDto")
        void shouldReturnCorrectItemDtoStructure() throws Exception {
            mockMvc.perform(get("/api/v1/items/seller/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").exists())
                    .andExpect(jsonPath("$[0].title").exists())
                    .andExpect(jsonPath("$[0].price").exists())
                    .andExpect(jsonPath("$[0].condition").exists())
                    .andExpect(jsonPath("$[0].status").exists());
        }

        @Test
        @Order(3)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe incluir Cache-Control header")
        void shouldIncludeCacheControlHeader() throws Exception {
            mockMvc.perform(get("/api/v1/items/seller/1"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Cache-Control", containsString("max-age=120")));
        }

        @Test
        @Order(4)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("❌ Debe retornar 404 cuando vendedor no tiene items")
        void shouldReturn404WhenSellerNotFound() throws Exception {
            mockMvc.perform(get("/api/v1/items/seller/99999"))
                    .andDo(print())
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("USER_NOT_FOUND"))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.message").value(containsString("99999")));
        }

        @Test
        @Order(5)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("❌ Debe retornar 400 con ID negativo")
        void shouldReturn400WithNegativeId() throws Exception {
            mockMvc.perform(get("/api/v1/items/seller/-1"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @Order(6)
        @DisplayName("❌ Debe retornar 403 sin autenticación")
        void shouldReturn403WithoutAuth() throws Exception {
            mockMvc.perform(get("/api/v1/items/seller/1"))
                    .andExpect(status().isForbidden());
        }

        @ParameterizedTest
        @ValueSource(longs = {1L, 2L, 3L, 4L, 5L})
        @Order(7)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar items para vendedores 1-5")
        void shouldReturnItemsForSellers1To5(Long sellerId) throws Exception {
            mockMvc.perform(get("/api/v1/items/seller/" + sellerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @Order(8)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe deserializar correctamente la lista de ItemDto")
        void shouldDeserializeItemDtoListCorrectly() throws Exception {
            MvcResult result = mockMvc.perform(get("/api/v1/items/seller/1"))
                    .andExpect(status().isOk())
                    .andReturn();

            String json = result.getResponse().getContentAsString();
            List<ItemDto> items = objectMapper.readValue(json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, ItemDto.class));

            assertThat(items).isNotEmpty();
            assertThat(items.get(0).getId()).isNotNull();
            assertThat(items.get(0).getTitle()).isNotEmpty();
        }
    }

    // ==================================================================================
    // GET /api/v1/items/price - Obtener items por rango de precio
    // ==================================================================================
    @Nested
    @DisplayName("GET /api/v1/items/price - Obtener Items por Rango de Precio")
    class GetItemsByPriceTests {

        @Test
        @Order(1)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar 200 OK con rango válido")
        void shouldReturn200WithValidRange() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "100")
                            .param("max", "2000"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @Order(2)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar items dentro del rango especificado")
        void shouldReturnItemsWithinPriceRange() throws Exception {
            MvcResult result = mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "1000")
                            .param("max", "1500"))
                    .andExpect(status().isOk())
                    .andReturn();

            String json = result.getResponse().getContentAsString();
            List<ItemDto> items = objectMapper.readValue(json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, ItemDto.class));

            // Verificar que todos los items están en el rango
            for (ItemDto item : items) {
                assertThat(item.getPrice())
                        .isGreaterThanOrEqualTo(new BigDecimal("1000"))
                        .isLessThanOrEqualTo(new BigDecimal("1500"));
            }
        }

        @Test
        @Order(3)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe incluir Cache-Control header")
        void shouldIncludeCacheControlHeader() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "100")
                            .param("max", "2000"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Cache-Control", containsString("max-age=120")));
        }

        @Test
        @Order(4)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("❌ Debe retornar 400 cuando min > max")
        void shouldReturn400WhenMinGreaterThanMax() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "2000")
                            .param("max", "100"))
                    .andDo(print())
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.message").value(containsString("minimum")));
        }

        @Test
        @Order(5)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("❌ Debe retornar 400 cuando falta parámetro min")
        void shouldReturn400WhenMinMissing() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("max", "1000"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @Order(6)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("❌ Debe retornar 400 cuando falta parámetro max")
        void shouldReturn400WhenMaxMissing() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "100"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @Order(7)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("❌ Debe retornar 400 con precio negativo")
        void shouldReturn400WithNegativePrice() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "-100")
                            .param("max", "1000"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @Order(8)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar lista vacía cuando no hay items en el rango")
        void shouldReturnEmptyListWhenNoItemsInRange() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "1")
                            .param("max", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @ParameterizedTest
        @CsvSource({
                "100, 500",
                "500, 1000",
                "1000, 1500",
                "1500, 2000",
                "2000, 3000"
        })
        @Order(9)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe aceptar diferentes rangos de precio")
        void shouldAcceptDifferentPriceRanges(int min, int max) throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", String.valueOf(min))
                            .param("max", String.valueOf(max)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @Order(10)
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe permitir min igual a max")
        void shouldAllowMinEqualsMax() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "1199")
                            .param("max", "1199"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @Order(11)
        @DisplayName("❌ Debe retornar 403 sin autenticación")
        void shouldReturn403WithoutAuth() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "100")
                            .param("max", "1000"))
                    .andExpect(status().isForbidden());
        }
    }

    // ==================================================================================
    // Tests de Content Negotiation
    // ==================================================================================
    @Nested
    @DisplayName("Content Negotiation Tests")
    class ContentNegotiationTests {

        @Test
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar JSON por defecto")
        void shouldReturnJsonByDefault() throws Exception {
            mockMvc.perform(get("/api/v1/items/1"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON));
        }

        @Test
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe aceptar Accept: application/json")
        void shouldAcceptJsonAcceptHeader() throws Exception {
            mockMvc.perform(get("/api/v1/items/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON));
        }
    }

    // ==================================================================================
    // Tests de respuesta de errores consistentes
    // ==================================================================================
    @Nested
    @DisplayName("Error Response Consistency Tests")
    class ErrorResponseConsistencyTests {

        @Test
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Error 404 debe tener estructura consistente")
        void error404ShouldHaveConsistentStructure() throws Exception {
            mockMvc.perform(get("/api/v1/items/99999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").exists())
                    .andExpect(jsonPath("$.status").exists())
                    .andExpect(jsonPath("$.message").exists())
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Error 400 debe tener estructura consistente")
        void error400ShouldHaveConsistentStructure() throws Exception {
            mockMvc.perform(get("/api/v1/items/price")
                            .param("min", "2000")
                            .param("max", "100"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").exists())
                    .andExpect(jsonPath("$.status").exists())
                    .andExpect(jsonPath("$.message").exists())
                    .andExpect(jsonPath("$.timestamp").exists());
        }
    }

    // ==================================================================================
    // Tests de integración con el servicio
    // ==================================================================================
    @Nested
    @DisplayName("Service Integration Tests")
    class ServiceIntegrationTests {

        @Test
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Debe retornar datos reales del repositorio")
        void shouldReturnRealDataFromRepository() throws Exception {
            // Verificar que retorna datos de import.sql
            MvcResult result = mockMvc.perform(get("/api/v1/items/1"))
                    .andExpect(status().isOk())
                    .andReturn();

            ItemDetailResponseDto dto = objectMapper.readValue(
                    result.getResponse().getContentAsString(),
                    ItemDetailResponseDto.class);

            // Verificar que coincide con datos de import.sql
            assertThat(dto.getTitle()).contains("Samsung");
            assertThat(dto.getPrice()).isEqualByComparingTo(new BigDecimal("1199.99"));
            assertThat(dto.getCondition()).isEqualTo("NEW");
            assertThat(dto.getStatus()).isEqualTo("ACTIVE");
        }

        @Test
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ La paginación debe coincidir con datos reales")
        void paginationShouldMatchRealData() throws Exception {
            // Contar items en el repositorio
            long totalItems = itemRepository.count();

            // Verificar que la paginación reporta el mismo total
            mockMvc.perform(get("/api/v1/items")
                            .param("size", "100"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(totalItems));
        }
    }

    // ==================================================================================
    // Tests de múltiples llamadas y consistencia
    // ==================================================================================
    @Nested
    @DisplayName("Multiple Calls Consistency Tests")
    class MultipleCallsTests {

        @Test
        @WithMockUser(username = "test", roles = {"USER"})
        @DisplayName("✅ Múltiples llamadas al mismo endpoint deben ser consistentes")
        void multipleCallsShouldBeConsistent() throws Exception {
            String firstResponse = mockMvc.perform(get("/api/v1/items/1"))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            String secondResponse = mockMvc.perform(get("/api/v1/items/1"))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            ItemDetailResponseDto first = objectMapper.readValue(firstResponse, ItemDetailResponseDto.class);
            ItemDetailResponseDto second = objectMapper.readValue(secondResponse, ItemDetailResponseDto.class);

            assertThat(first.getId()).isEqualTo(second.getId());
            assertThat(first.getTitle()).isEqualTo(second.getTitle());
            assertThat(first.getPrice()).isEqualByComparingTo(second.getPrice());
        }
    }
}
