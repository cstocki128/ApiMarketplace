package com.hackerrank.sample;


import com.hackerrank.sample.config.security.JwtUtil;
import com.hackerrank.sample.dto.ItemDto;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de Integración de Resiliencia con Autenticación JWT
 * Estos tests prueban el comportamiento real del sistema con BD y configuraciones reales
 *
 * NOTA: Requiere que la aplicación esté ejecutándose con datos de prueba
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ItemResilienceIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Autowired
    private JwtUtil jwtUtil;

    private String jwtToken;
    private HttpHeaders authHeaders;

    @BeforeEach
    void setUp() {
        // Reset circuit breaker antes de cada test
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("items");
        circuitBreaker.reset();

        // Obtener token JWT para los tests
        if (jwtToken == null) {
            jwtToken = obtenerTokenJWT();
        }

        // Configurar headers con Authorization
        authHeaders = new HttpHeaders();
        authHeaders.setBearerAuth(jwtToken);
        authHeaders.setContentType(MediaType.APPLICATION_JSON);
    }

    /**
     * Obtiene un token JWT válido para los tests
     */
    String token;
    private String obtenerTokenJWT() {
        // Opción 1: Login con credenciales de test
        try {
            Map<String, String> loginRequest = Map.of(
                    "username", "test",
                    "password", "12345678"
            );

            ResponseEntity<Map> loginResponse = restTemplate.postForEntity(
                    "/api/v1/auth/login",
                    loginRequest,
                    Map.class
            );

            if (loginResponse.getStatusCode() == HttpStatus.OK && loginResponse.getBody() != null) {
                 token = (String) loginResponse.getBody().get("token");
            }
        } catch (Exception e) {
            System.out.println("Login falló, generando token directamente: " + e.getMessage());
        }

        return token;
    }

    /**
     * Helper para hacer requests GET autenticados
     */
    private <T> ResponseEntity<T> getWithAuth(String url, Class<T> responseType) {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders);
        return restTemplate.exchange(url, HttpMethod.GET, entity, responseType);
    }

    /**
     * Helper para hacer requests POST autenticados
     */
    private <T> ResponseEntity<T> postWithAuth(String url, Object body, Class<T> responseType) {
        HttpEntity<Object> entity = new HttpEntity<>(body, authHeaders);
        return restTemplate.exchange(url, HttpMethod.POST, entity, responseType);
    }

    // ===============================================
    // TESTS DE CACHE
    // ===============================================

    @Test
    @Order(1)
    @DisplayName("Cache - Primera llamada debe consultar BD, segunda debe usar cache")
    void cache_FirstCallHitDB_SecondCallUseCache() throws InterruptedException {
        // Act - Primera llamada
        long startTime1 = System.currentTimeMillis();
        ResponseEntity<ItemDetailResponseDto> response1 =
                getWithAuth("/api/v1/items/1", ItemDetailResponseDto.class);
        long duration1 = System.currentTimeMillis() - startTime1;

        // Esperar un momento
        Thread.sleep(100);

        // Act - Segunda llamada (debería venir del cache)
        long startTime2 = System.currentTimeMillis();
        ResponseEntity<ItemDetailResponseDto> response2 =
                getWithAuth("/api/v1/items/1", ItemDetailResponseDto.class);
        long duration2 = System.currentTimeMillis() - startTime2;

        // Assert
        assertThat(response1.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response2.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response1.getBody()).isEqualTo(response2.getBody());

        // La segunda llamada debería ser más rápida (viene del cache)
        System.out.println("Primera llamada (BD): " + duration1 + "ms");
        System.out.println("Segunda llamada (Cache): " + duration2 + "ms");
        assertThat(duration2).isLessThan(duration1);
    }

    @Test
    @Order(2)
    @DisplayName("Cache - Diferentes parámetros deben generar diferentes entradas de cache")
    void cache_DifferentParamsCreateDifferentCacheEntries() {
        // Act
        ResponseEntity<ItemDetailResponseDto> item1 =
                getWithAuth("/api/v1/items/1", ItemDetailResponseDto.class);
        ResponseEntity<ItemDetailResponseDto> item2 =
                getWithAuth("/api/v1/items/2", ItemDetailResponseDto.class);
        ResponseEntity<ItemDetailResponseDto> item1Again =
                getWithAuth("/api/v1/items/1", ItemDetailResponseDto.class);

        // Assert
        assertThat(item1.getBody()).isNotNull();
        assertThat(item2.getBody()).isNotNull();
        assertThat(item1.getBody().getId()).isEqualTo(1L);
        assertThat(item2.getBody().getId()).isEqualTo(2L);
        assertThat(item1.getBody()).isEqualTo(item1Again.getBody());
    }

    // ===============================================
    // TESTS DE CIRCUIT BREAKER
    // ===============================================

    @Test
    @Order(3)
    @DisplayName("Circuit Breaker - Debe permanecer CLOSED con requests exitosos")
    void circuitBreaker_StaysClosedOnSuccessfulRequests() {
        // Act - Hacer múltiples llamadas exitosas
        for (int i = 1; i <= 5; i++) {
            ResponseEntity<ItemDetailResponseDto> response =
                    getWithAuth("/api/v1/items/" + i, ItemDetailResponseDto.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        }

        // Assert
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("items");
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        assertThat(circuitBreaker.getMetrics().getNumberOfSuccessfulCalls()).isGreaterThanOrEqualTo(5);
    }

    @Test
    @Order(4)
    @DisplayName("Circuit Breaker - ItemNotFoundException NO debe activarlo")
    void circuitBreaker_NotFoundDoesNotOpenCircuit() {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("items");

        // Act - Hacer múltiples llamadas a items que no existen
        for (int i = 9990; i < 10000; i++) {
            ResponseEntity<String> response =
                    getWithAuth("/api/v1/items/" + i, String.class);
            // Esperamos 404, no 503
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        // Assert - El circuit breaker debe seguir CLOSED
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        System.out.println("Circuit Breaker estado: " + circuitBreaker.getState());
        System.out.println("Failed calls: " + circuitBreaker.getMetrics().getNumberOfFailedCalls());
    }

    // ===============================================
    // TESTS DE AUTENTICACIÓN
    // ===============================================

    @Test
    @Order(5)
    @DisplayName("Autenticación - Request sin token debe fallar con 401/403")
    void authentication_RequestWithoutTokenFails() {

        ResponseEntity<ItemDetailResponseDto> response =
                restTemplate.getForEntity("/api/v1/items/1", ItemDetailResponseDto.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @Order(6)
    @DisplayName("Autenticación - Request con token válido debe funcionar")
    void authentication_RequestWithValidTokenSucceeds() {
        // Act
        ResponseEntity<ItemDetailResponseDto> response =
                getWithAuth("/api/v1/items/1", ItemDetailResponseDto.class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    @Order(7)
    @DisplayName("Autenticación - Request con token inválido debe fallar")
    void authentication_RequestWithInvalidTokenFails() {
        // Arrange - Headers con token inválido
        HttpHeaders invalidHeaders = new HttpHeaders();
        invalidHeaders.setBearerAuth("token_invalido_123");
        invalidHeaders.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Void> entity = new HttpEntity<>(invalidHeaders);


        ResponseEntity<String> response = restTemplate.exchange(
                "/api/v1/items/1", HttpMethod.GET, entity, String.class);
        assertThat(response.getStatusCode()).isIn(HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN);
    }

    // ===============================================
    // TESTS DE RETRY
    // ===============================================

    @Test
    @Order(8)
    @DisplayName("Retry - ItemNotFoundException NO debe reintentarse")
    void retry_BusinessExceptionsNotRetried() {
        // Act
        long startTime = System.currentTimeMillis();
        ResponseEntity<String> response =
                getWithAuth("/api/v1/items/99999", String.class);
        long duration = System.currentTimeMillis() - startTime;

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        // Si hubiera retry, tomaría al menos 1500ms (3 intentos con 500ms wait)
        // Sin retry, debería ser rápido
        assertThat(duration).isLessThan(1000);
        System.out.println("Request duración: " + duration + "ms (esperado <1000ms sin retry)");
    }

    // ===============================================
    // TESTS DE BULKHEAD
    // ===============================================

    @Test
    @Order(9)
    @DisplayName("Bulkhead - Debe permitir hasta 100 llamadas concurrentes a getAllItems")
    void bulkhead_AllowsConfiguredConcurrentCalls() throws InterruptedException {
        int numberOfThreads = 50; // Menor que el límite de 100
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);

        // Act - Hacer llamadas concurrentes con autenticación
        for (int i = 0; i < numberOfThreads; i++) {
            final int page = i;
            executorService.submit(() -> {
                try {
                    ResponseEntity<String> response =
                            getWithAuth("/api/v1/items?page=" + page + "&size=10", String.class);
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                } finally {
                    latch.countDown();
                }
            });
        }

        // Wait for all threads to complete
        boolean completed = latch.await(30, TimeUnit.SECONDS);

        // Assert
        assertThat(completed).isTrue();
        executorService.shutdown();
    }

    // ===============================================
    // TESTS DE ESCENARIOS REALES
    // ===============================================

    @Test
    @Order(10)
    @DisplayName("Escenario Real - Mezcla de requests exitosos y fallidos")
    void realScenario_MixedSuccessAndFailures() {
        // Act & Assert
        // 5 requests exitosos
        for (int i = 1; i <= 5; i++) {
            ResponseEntity<ItemDetailResponseDto> response =
                    getWithAuth("/api/v1/items/" + i, ItemDetailResponseDto.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        }

        // 3 requests con ItemNotFoundException (no deben afectar circuit breaker)
        for (int i = 9997; i <= 9999; i++) {
            ResponseEntity<String> response =
                    getWithAuth("/api/v1/items/" + i, String.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        // 5 requests exitosos más
        for (int i = 6; i <= 10; i++) {
            ResponseEntity<ItemDetailResponseDto> response =
                    getWithAuth("/api/v1/items/" + i, ItemDetailResponseDto.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        }

        // Assert - Circuit breaker debe seguir closed
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("items");
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);

        System.out.println("\n=== Métricas del Circuit Breaker ===");
        System.out.println("Estado: " + circuitBreaker.getState());
        System.out.println("Llamadas exitosas: " + circuitBreaker.getMetrics().getNumberOfSuccessfulCalls());
        System.out.println("Llamadas fallidas: " + circuitBreaker.getMetrics().getNumberOfFailedCalls());
        System.out.println("Failure rate: " + circuitBreaker.getMetrics().getFailureRate() + "%");
    }

    @Test
    @Order(11)
    @DisplayName("Performance - Múltiples requests deben beneficiarse del cache")
    void performance_CachingImprovesResponseTime() throws InterruptedException {
        // Warm up
        getWithAuth("/api/v1/items/1", ItemDetailResponseDto.class);
        Thread.sleep(100);

        // Act - Medir 10 requests al mismo item (deberían venir del cache)
        long totalDuration = 0;
        for (int i = 0; i < 10; i++) {
            long startTime = System.currentTimeMillis();
            ResponseEntity<ItemDetailResponseDto> response =
                    getWithAuth("/api/v1/items/1", ItemDetailResponseDto.class);
            long duration = System.currentTimeMillis() - startTime;
            totalDuration += duration;

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        }

        long averageDuration = totalDuration / 10;

        // Assert - El promedio debería ser muy bajo (cache)
        System.out.println("Duración promedio con cache: " + averageDuration + "ms");
        assertThat(averageDuration).isLessThan(50); // Muy rápido con cache
    }
}







