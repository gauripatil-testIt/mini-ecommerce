package com.example.ecommerce;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Long createProduct(String sku) throws Exception {
        String body = """
                {"name":"Widget","sku":"%s","price":19.99,"stock":10,"status":"ACTIVE"}
                """.formatted(sku);
        String response = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(response);
        return node.get("id").asLong();
    }

    @Test
    void createsAndReadsProduct() throws Exception {
        Long id = createProduct("SKU-CREATE");

        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Widget"))
                .andExpect(jsonPath("$.sku").value("SKU-CREATE"))
                .andExpect(jsonPath("$.stock").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void listsProducts() throws Exception {
        createProduct("SKU-LIST");

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void updatesProduct() throws Exception {
        Long id = createProduct("SKU-UPDATE");

        String body = """
                {"name":"Widget Pro","sku":"SKU-UPDATE","price":29.99,"stock":5,"status":"INACTIVE"}
                """;
        mockMvc.perform(put("/api/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Widget Pro"))
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void deletesProduct() throws Exception {
        Long id = createProduct("SKU-DELETE");

        mockMvc.perform(delete("/api/products/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidPayload() throws Exception {
        String body = """
                {"name":"","sku":"","price":-1,"stock":-5,"status":"ACTIVE"}
                """;
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDuplicateSku() throws Exception {
        createProduct("SKU-DUP");

        String body = """
                {"name":"Widget","sku":"SKU-DUP","price":19.99,"stock":10,"status":"ACTIVE"}
                """;
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForMissingProduct() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999999L))
                .andExpect(status().isNotFound());
    }
}
