package com.hackerrank.sample;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.Assert.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest
@AutoConfigureMockMvc
@Slf4j
class ItemControllerPerformanceTest {

    @Autowired
    private MockMvc mockMvc;
    private String token;

    @BeforeEach
    public void getToken() throws Exception { //Obtiene Token
        String jsonLogin = """
        {
            "username": "jsmith",
            "password": "12345678"
        }
        """;

        MvcResult result = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonLogin)
                ).andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        // extraer el token con Jackson
        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = mapper.readTree(responseBody);
        this.token = node.get("token").asText();
    }

    @Test
    void testGetItemPerformance() throws Exception {
        int requests = 1500;
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < requests; i++) {
            mockMvc.perform(get("/api/v1/items/1").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
        }

        long duration = System.currentTimeMillis() - startTime;
        double avgLatency = (double) duration / requests;

        log.info("GET - getItemDetail");
        log.info("Processed ", requests ," in ",duration, "ms");
        log.info("Average latency: ", avgLatency, " ms");

        assertThat(avgLatency).isLessThan(50.0); // < 50ms promedio
    }

    @Test
    void testGetItemsPerformance() throws Exception {
        int requests = 1500;
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < requests; i++) {
            mockMvc.perform(get("/api/v1/items").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
        }

        long duration = System.currentTimeMillis() - startTime;
        double avgLatency = (double) duration / requests;

        log.info("GET - GetItems");
        log.info("Processed {} in {}", requests, duration);
        log.info("Average latency: {} ms", avgLatency);

        assertThat(avgLatency).isLessThan(50.0); // < 50ms promedio
    }

    @Test
    void testGetSellerItemsPerformance() throws Exception {
        int requests = 1500;
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < requests; i++) {
            mockMvc.perform(get("/api/v1/items/seller/2").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
        }

        long duration = System.currentTimeMillis() - startTime;
        double avgLatency = (double) duration / requests;

        log.info("GET - GetSellerItems");
        log.info("Processed {} in {}", requests, duration);
        log.info("Average latency: {} ms", avgLatency);

        assertThat(avgLatency).isLessThan(50.0); // < 50ms promedio
    }

    @Test
    void testGetItemsByPriceBetweenPerformance() throws Exception {
        int requests = 1500;
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < requests; i++) {
            mockMvc.perform(get("/api/v1/items/price?min=100&max=100000").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
        }

        long duration = System.currentTimeMillis() - startTime;
        double avgLatency = (double) duration / requests;

        log.info("GET - GetItemsByPriceBetween");
        log.info("Processed {} in {}", requests, duration);
        log.info("Average latency: {} ms", avgLatency);

        assertThat(avgLatency).isLessThan(50.0); // < 50ms promedio
    }
}
