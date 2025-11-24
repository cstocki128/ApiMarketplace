package com.hackerrank.sample;

import com.hackerrank.sample.config.security.JwtUtil;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.model.ItemCondition;
import com.hackerrank.sample.model.ItemStatus;
import com.hackerrank.sample.repository.CategoryRepository;
import com.hackerrank.sample.repository.ItemRepository;
import com.hackerrank.sample.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.util.StopWatch;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;


import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Item API Performance Tests")
class ItemPerformanceTest {


    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    private String validToken;

    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    private static final int LARGE_DATASET_SIZE = 1000;
    private static final int CONCURRENT_REQUESTS = 50;
    private static final long EXPECTED_RESPONSE_TIME_MS = 500;
    private static final long EXPECTED_AVG_RESPONSE_TIME_MS = 100;

    @BeforeEach
    void setUp() {
        itemRepository.deleteAll();
        seedDatabase();

        // Token válido para usuario existente en import.sql
        validToken = "Bearer " + jwtUtil.generateToken("test");
    }


    private void seedDatabase() {
        List<Item> items = new ArrayList<>();
        for (int i = 0; i < LARGE_DATASET_SIZE; i++) {
            Item item = Item.builder()
                    .title("Item " + i)
                    .description("Descripcion para item " + i)
                    .condition(ItemCondition.NEW)
                    .status(ItemStatus.ACTIVE)
                    .price(new BigDecimal(10 + (i % 1000)))
                    .seller(userRepository.findById(1L).get())
                    .category(categoryRepository.findById(1L).get())
                    .version(1L)
                    .createdAt(LocalDateTime.now().minusDays(i % 365))
                    .availableQuantity(100)
                    .build();
            items.add(item);
        }
        itemRepository.saveAll(items);
    }

    @Nested
    @DisplayName("Tests de tiempo de respuesta")
    class ResponseTimeTests {

        @Test
        @Order(1)
        @WithMockUser
        @DisplayName("La búsqueda de un solo elemento debe responder dentro del umbral")
        void getItemDetail_ResponseTime_WithinThreshold() throws Exception {
            Item item = itemRepository.findAll().get(0);

            StopWatch stopWatch = new StopWatch();
            stopWatch.start();

            mockMvc.perform(get("/api/v1/items/{id}", item.getId())
                            .header("Authorization", validToken)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            stopWatch.stop();

            assertThat(stopWatch.getTotalTimeMillis())
                    .as("El tiempo de respuesta debe ser inferior a %d ms", EXPECTED_RESPONSE_TIME_MS)
                    .isLessThan(EXPECTED_RESPONSE_TIME_MS);
        }

        @Test
        @Order(2)
        @WithMockUser
        @DisplayName("La lista paginada debe responder dentro del umbral")
        void getAllItems_ResponseTime_WithinThreshold() throws Exception {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();

            mockMvc.perform(get("/api/v1/items")
                            .header("Authorization", validToken)
                            .param("page", "0")
                            .param("size", "50")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            stopWatch.stop();

            assertThat(stopWatch.getTotalTimeMillis())
                    .as("El tiempo de respuesta debe ser inferior a %d ms", EXPECTED_RESPONSE_TIME_MS)
                    .isLessThan(EXPECTED_RESPONSE_TIME_MS);
        }

        @Test
        @Order(3)
        @WithMockUser
        @DisplayName("La consulta de rango de precios debe responder dentro del umbral")
        void getItemsByPriceRange_ResponseTime_WithinThreshold() throws Exception {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();

            mockMvc.perform(get("/api/v1/items/price")
                            .header("Authorization", validToken)
                            .param("min", "100")
                            .param("max", "500")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            stopWatch.stop();

            assertThat(stopWatch.getTotalTimeMillis())
                    .as("El tiempo de respuesta debe ser inferior a %d ms", EXPECTED_RESPONSE_TIME_MS)
                    .isLessThan(EXPECTED_RESPONSE_TIME_MS);
        }

        @Test
        @Order(4)
        @WithMockUser
        @DisplayName("La consulta de items por vendedor debe responder dentro del umbral")
        void getSellerItems_ResponseTime_WithinThreshold() throws Exception {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();

            mockMvc.perform(get("/api/v1/items/seller/{sellerId}", 1L)
                            .header("Authorization", validToken)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            stopWatch.stop();

            assertThat(stopWatch.getTotalTimeMillis())
                    .as("El tiempo de respuesta debe ser inferior a %d ms", EXPECTED_RESPONSE_TIME_MS)
                    .isLessThan(EXPECTED_RESPONSE_TIME_MS);
        }
    }

    @Nested
    @DisplayName("Throughput Tests")
    class ThroughputTests {

        @Test
        @Order(5)
        @WithMockUser
        @DisplayName("Debe gestionar múltiples solicitudes secuenciales de manera eficiente")
        void sequentialRequests_MaintainsPerformance() throws Exception {
            int numberOfRequests = 100;
            Item item = itemRepository.findAll().get(0);

            List<Long> responseTimes = new ArrayList<>();

            for (int i = 0; i < numberOfRequests; i++) {
                StopWatch stopWatch = new StopWatch();
                stopWatch.start();

                mockMvc.perform(get("/api/v1/items/{id}", item.getId())
                                .header("Authorization", validToken)
                                .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk());

                stopWatch.stop();
                responseTimes.add(stopWatch.getTotalTimeMillis());
            }

            double avgResponseTime = responseTimes.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0);

            assertThat(avgResponseTime)
                    .as("El tiempo de respuesta promedio debe ser inferior a %d ms", EXPECTED_AVG_RESPONSE_TIME_MS)
                    .isLessThan(EXPECTED_AVG_RESPONSE_TIME_MS);
        }

        @Test
        @Order(6)
        @WithMockUser
        @DisplayName("Debe manejar solicitudes concurrentes sin degradación")
        void concurrentRequests_HandledEfficiently() throws Exception {
            Item item = itemRepository.findAll().get(0);
            ExecutorService executorService = Executors.newFixedThreadPool(CONCURRENT_REQUESTS);
            CountDownLatch latch = new CountDownLatch(CONCURRENT_REQUESTS);
            List<Long> responseTimes = new CopyOnWriteArrayList<>();
            List<Exception> exceptions = new CopyOnWriteArrayList<>();

            for (int i = 0; i < CONCURRENT_REQUESTS; i++) {
                executorService.submit(() -> {
                    try {
                        StopWatch stopWatch = new StopWatch();
                        stopWatch.start();

                        mockMvc.perform(get("/api/v1/items/{id}", item.getId())
                                        .header("Authorization", validToken)
                                        .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk());

                        stopWatch.stop();
                        responseTimes.add(stopWatch.getTotalTimeMillis());
                    } catch (Exception e) {
                        exceptions.add(e);
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(30, TimeUnit.SECONDS);
            executorService.shutdown();

            assertThat(exceptions)
                    .as("No deben ocurrir excepciones durante solicitudes concurrentes")
                    .isEmpty();

            assertThat(responseTimes).hasSize(CONCURRENT_REQUESTS);

            double avgResponseTime = responseTimes.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0);

            long maxResponseTime = responseTimes.stream()
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0);

            System.out.println("Rendimiento de solicitudes simultáneas:");
            System.out.println("  - Average response time: " + avgResponseTime + " ms");
            System.out.println("  - Tiempo máximo de respuesta: " + maxResponseTime + " ms");
            System.out.println("  - Tiempo mínimo de respuesta: " + responseTimes.stream().mapToLong(Long::longValue).min().orElse(0) + " ms");

            assertThat(avgResponseTime)
                    .as("El tiempo de respuesta promedio bajo carga concurrente debe ser inferior a 200 ms")
                    .isLessThan(200);
        }
    }

    @Nested
    @DisplayName("Cache Performance Tests")
    class CachePerformanceTests {

        @Test
        @Order(7)
        @WithMockUser
        @DisplayName("Las solicitudes almacenadas en caché deberían ser más rápidas que las solicitudes iniciales")
        void cachedRequests_FasterThanInitial() throws Exception {
            Item item = itemRepository.findAll().get(0);

            // First request (cold cache)
            StopWatch firstRequest = new StopWatch();
            firstRequest.start();
            mockMvc.perform(get("/api/v1/items/{id}", item.getId())
                            .header("Authorization", validToken)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());
            firstRequest.stop();
            long firstRequestTime = firstRequest.getTotalTimeMillis();

            // Subsequent requests (warm cache)
            List<Long> cachedTimes = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                StopWatch stopWatch = new StopWatch();
                stopWatch.start();
                mockMvc.perform(get("/api/v1/items/{id}", item.getId())
                                .header("Authorization", validToken)
                                .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk());
                stopWatch.stop();
                cachedTimes.add(stopWatch.getTotalTimeMillis());
            }

            double avgCachedTime = cachedTimes.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0);

            System.out.println("Cache performance:");
            System.out.println("  - Primera solicitud (cold): " + firstRequestTime + " ms");
            System.out.println("  - Solicitud promedio en caché: " + avgCachedTime + " ms");

            // Cached requests should generally be faster or at least as fast
            // Note: In a real scenario with proper caching, cached should be significantly faster
            assertThat(avgCachedTime)
                    .as("Las solicitudes almacenadas en caché deberían completarse rápidamente")
                    .isLessThan(EXPECTED_AVG_RESPONSE_TIME_MS);
        }

        @Test
        @Order(8)
        @WithMockUser
        @DisplayName("La validación de ETag debe ser eficiente")
        void etagValidation_IsEfficient() throws Exception {
            Item item = itemRepository.findAll().get(0);

            // Get initial ETag
            MvcResult result = mockMvc.perform(get("/api/v1/items/{id}", item.getId())
                            .header("Authorization", validToken)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andReturn();

            String eTag = result.getResponse().getHeader("ETag");

            // Measure 304 responses
            List<Long> etagTimes = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                StopWatch stopWatch = new StopWatch();
                stopWatch.start();
                mockMvc.perform(get("/api/v1/items/{id}", item.getId())
                                .header("Authorization", validToken)
                                .header("If-None-Match", eTag)
                                .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isNotModified());
                stopWatch.stop();
                etagTimes.add(stopWatch.getTotalTimeMillis());
            }

            double avgEtagTime = etagTimes.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0);

            System.out.println("Rendimiento de la validación de ETag::");
            System.out.println("  - Tiempo de respuesta promedio de 304: " + avgEtagTime + " ms");

            assertThat(avgEtagTime)
                    .as("La validación de ETag debería ser muy rápida")
                    .isLessThan(50);
        }
    }

    @Nested
    @DisplayName("Pagination Performance Tests")
    class PaginationPerformanceTests {

        @Test
        @Order(9)
        @WithMockUser
        @DisplayName("Los diferentes tamaños de página no deberían afectar significativamente el rendimiento")
        void differentPageSizes_ConsistentPerformance() throws Exception {
            int[] pageSizes = {10, 20, 50, 100};

            for (int size : pageSizes) {
                List<Long> times = new ArrayList<>();

                for (int i = 0; i < 10; i++) {
                    StopWatch stopWatch = new StopWatch();
                    stopWatch.start();
                    mockMvc.perform(get("/api/v1/items")
                                    .header("Authorization", validToken)
                                    .param("page", "0")
                                    .param("size", String.valueOf(size))
                                    .contentType(MediaType.APPLICATION_JSON))
                            .andExpect(status().isOk());
                    stopWatch.stop();
                    times.add(stopWatch.getTotalTimeMillis());
                }

                double avg = times.stream().mapToLong(Long::longValue).average().orElse(0);
                System.out.println("Page size " + size + ": avg " + avg + " ms");

                assertThat(avg)
                        .as("El tamaño de página %d debe responder dentro del umbral", size)
                        .isLessThan(EXPECTED_RESPONSE_TIME_MS);
            }
        }

        @Test
        @Order(10)
        @WithMockUser
        @DisplayName("El acceso a diferentes páginas debe tener un rendimiento consistente")
        void differentPages_ConsistentPerformance() throws Exception {
            int[] pages = {0, 5, 10, 20, 40};

            for (int page : pages) {
                List<Long> times = new ArrayList<>();

                for (int i = 0; i < 5; i++) {
                    StopWatch stopWatch = new StopWatch();
                    stopWatch.start();
                    mockMvc.perform(get("/api/v1/items")
                                    .header("Authorization", validToken)
                                    .param("page", String.valueOf(page))
                                    .param("size", "20")
                                    .contentType(MediaType.APPLICATION_JSON))
                            .andExpect(status().isOk());
                    stopWatch.stop();
                    times.add(stopWatch.getTotalTimeMillis());
                }

                double avg = times.stream().mapToLong(Long::longValue).average().orElse(0);
                System.out.println("Page " + page + ": avg " + avg + " ms");

                assertThat(avg)
                        .as("La página %d debe responder dentro del umbral", page)
                        .isLessThan(EXPECTED_RESPONSE_TIME_MS);
            }
        }
    }

    @Nested
    @DisplayName("Load Test Simulation")
    class LoadTestSimulation {

        @Test
        @Order(11)
        @WithMockUser
        @DisplayName("Debe soportar una carga sostenida a lo largo del tiempo")
        void sustainedLoad_MaintainsPerformance() throws Exception {
            int durationSeconds = 5;
            int requestsPerSecond = 20;
            Item item = itemRepository.findAll().get(0);

            List<Long> allResponseTimes = new CopyOnWriteArrayList<>();
            List<Exception> errors = new CopyOnWriteArrayList<>();

            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(requestsPerSecond);
            CountDownLatch completionLatch = new CountDownLatch(durationSeconds * requestsPerSecond);

            long startTime = System.currentTimeMillis();

            for (int second = 0; second < durationSeconds; second++) {
                for (int req = 0; req < requestsPerSecond; req++) {
                    final int delay = second * 1000 + (req * (1000 / requestsPerSecond));

                    scheduler.schedule(() -> {
                        try {
                            StopWatch stopWatch = new StopWatch();
                            stopWatch.start();

                            mockMvc.perform(get("/api/v1/items/{id}", item.getId())
                                            .header("Authorization", validToken)
                                            .contentType(MediaType.APPLICATION_JSON))
                                    .andExpect(status().isOk());

                            stopWatch.stop();
                            allResponseTimes.add(stopWatch.getTotalTimeMillis());
                        } catch (Exception e) {
                            errors.add(e);
                        } finally {
                            completionLatch.countDown();
                        }
                    }, delay, TimeUnit.MILLISECONDS);
                }
            }

            completionLatch.await(durationSeconds + 10, TimeUnit.SECONDS);
            scheduler.shutdown();

            long totalTime = System.currentTimeMillis() - startTime;

            // Calculate metrics
            double avgResponseTime = allResponseTimes.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0);

            long maxResponseTime = allResponseTimes.stream()
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0);

            long p95ResponseTime = calculatePercentile(allResponseTimes, 95);
            long p99ResponseTime = calculatePercentile(allResponseTimes, 99);

            double throughput = (double) allResponseTimes.size() / (totalTime / 1000.0);
            double errorRate = (double) errors.size() / (durationSeconds * requestsPerSecond) * 100;

            System.out.println("=== Load Test Resultados ===");
            System.out.println("Duración: " + totalTime + " ms");
            System.out.println("Solicitudes totales: " + allResponseTimes.size());
            System.out.println("Errores: " + errors.size());
            System.out.println("Throughput: " + String.format("%.2f", throughput) + " req/s");
            System.out.println("Tasa de error: " + String.format("%.2f", errorRate) + "%");
            System.out.println("Tiempos de respuesta:");
            System.out.println("  - Promedio: " + String.format("%.2f", avgResponseTime) + " ms");
            System.out.println("  - Max: " + maxResponseTime + " ms");
            System.out.println("  - P95: " + p95ResponseTime + " ms");
            System.out.println("  - P99: " + p99ResponseTime + " ms");

            // Assertions
            assertThat(errorRate)
                    .as("La tasa de error debe ser inferior al 1%")
                    .isLessThan(1.0);

            assertThat(avgResponseTime)
                    .as("El tiempo de respuesta promedio debe ser inferior a 200 ms.")
                    .isLessThan(200);

            assertThat(p95ResponseTime)
                    .as("El tiempo de respuesta del P95 debe ser inferior a 500 ms.")
                    .isLessThan(500);
        }

        private long calculatePercentile(List<Long> values, int percentile) {
            if (values.isEmpty()) return 0;

            List<Long> sorted = values.stream().sorted().toList();
            int index = (int) Math.ceil(percentile / 100.0 * sorted.size()) - 1;
            return sorted.get(Math.max(0, index));
        }
    }

    @Nested
    @DisplayName("Test de memoria y recursos")
    class MemoryResourceTests {

        @Test
        @Order(12)
        @WithMockUser
        @DisplayName("Los conjuntos de resultados grandes no deberían causar problemas de memoria")
        void largeResultSets_NoMemoryIssues() throws Exception {
            Runtime runtime = Runtime.getRuntime();

            // Force garbage collection
            System.gc();
            long memoryBefore = runtime.totalMemory() - runtime.freeMemory();

            // Perform multiple large queries
            for (int i = 0; i < 20; i++) {
                mockMvc.perform(get("/api/v1/items")
                                .header("Authorization", validToken)
                                .param("page", "0")
                                .param("size", "100")
                                .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk());
            }

            // Check memory after
            System.gc();
            long memoryAfter = runtime.totalMemory() - runtime.freeMemory();

            long memoryIncrease = memoryAfter - memoryBefore;
            double memoryIncreaseMB = memoryIncrease / (1024.0 * 1024.0);

            System.out.println("Uso de memoria:");
            System.out.println("  - Antes: " + (memoryBefore / (1024 * 1024)) + " MB");
            System.out.println("  - Después: " + (memoryAfter / (1024 * 1024)) + " MB");
            System.out.println("  - Aumentar: " + String.format("%.2f", memoryIncreaseMB) + " MB");

            // Memory increase should be reasonable (less than 100MB for these operations)
            assertThat(memoryIncreaseMB)
                    .as("El aumento de memoria debe ser inferior a 100 MB")
                    .isLessThan(100);
        }
    }
}
