package com.qualityguard;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qualityguard.controller.ProductController;
import com.qualityguard.entity.Product;
import com.qualityguard.service.StoreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StoreService storeService;

    @Test
    void getAllProductsShouldReturnSuccess() throws Exception {
        Product product = new Product(
            "Laptop", "Test laptop",
            new BigDecimal("55000"), 10, "Electronics"
        );

        when(storeService.getProducts()).thenReturn(List.of(product));

        mockMvc.perform(get("/api/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Laptop"))
            .andExpect(jsonPath("$[0].category").value("Electronics"));
    }

    @Test
    void searchProductsShouldReturnMatchingProducts() throws Exception {
        Product product = new Product(
            "Laptop", "Test laptop",
            new BigDecimal("55000"), 10, "Electronics"
        );

        when(storeService.searchProducts("Laptop"))
            .thenReturn(List.of(product));

        mockMvc.perform(get("/api/products/search")
                .param("keyword", "Laptop"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Laptop"));
    }

    @Test
    void addProductShouldReturnCreatedProduct() throws Exception {
        Product product = new Product(
            "Laptop", "Test laptop",
            new BigDecimal("55000"), 10, "Electronics"
        );

        when(storeService.addProduct(any(Product.class)))
            .thenReturn(product);

        String requestBody = """
            {
              "name": "Laptop",
              "description": "Test laptop",
              "price": 55000,
              "stock": 10,
              "category": "Electronics"
            }
            """;

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Laptop"))
            .andExpect(jsonPath("$.price").value(55000));
    }
}
