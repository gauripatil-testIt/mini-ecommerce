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

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderApiTests {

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
        return objectMapper.readTree(response).get("id").asLong();
    }

    private Long createCustomer(String email) throws Exception {
        String body = """
                {"firstName":"Ada","lastName":"Lovelace","email":"%s","phone":"123","address":"Somewhere"}
                """.formatted(email);
        String response = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private Long createOrder(Long customerId, Long productId) throws Exception {
        String body = """
                {"customerId":%d,"productId":%d,"quantity":2,"status":"NEW"}
                """.formatted(customerId, productId);
        String response = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    void createsOrderAndCopiesUnitPriceFromProduct() throws Exception {
        Long productId = createProduct("SKU-ORD-CREATE");
        Long customerId = createCustomer("ada-create@example.com");
        Long orderId = createOrder(customerId, productId);

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.productId").value(productId))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.unitPrice").value(19.99))
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    void listsOrders() throws Exception {
        Long productId = createProduct("SKU-ORD-LIST");
        Long customerId = createCustomer("ada-list@example.com");
        createOrder(customerId, productId);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void updatesOrder() throws Exception {
        Long productId = createProduct("SKU-ORD-UPDATE");
        Long customerId = createCustomer("ada-update@example.com");
        Long orderId = createOrder(customerId, productId);

        String body = """
                {"customerId":%d,"productId":%d,"quantity":5,"status":"PAID"}
                """.formatted(customerId, productId);
        mockMvc.perform(put("/api/orders/{id}", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    void deletesOrder() throws Exception {
        Long productId = createProduct("SKU-ORD-DELETE");
        Long customerId = createCustomer("ada-delete@example.com");
        Long orderId = createOrder(customerId, productId);

        mockMvc.perform(delete("/api/orders/{id}", orderId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsOrderForUnknownProduct() throws Exception {
        Long customerId = createCustomer("ada-unknown-product@example.com");
        String body = """
                {"customerId":%d,"productId":999999,"quantity":1,"status":"NEW"}
                """.formatted(customerId);
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidOrderPayload() throws Exception {
        Long customerId = createCustomer("ada-invalid@example.com");
        String body = """
                {"customerId":%d,"productId":null,"quantity":0,"status":"NEW"}
                """.formatted(customerId);
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
