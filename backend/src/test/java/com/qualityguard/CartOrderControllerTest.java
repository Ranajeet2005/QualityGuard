package com.qualityguard;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qualityguard.controller.CartController;
import com.qualityguard.controller.OrderController;
import com.qualityguard.dto.CartRequest;
import com.qualityguard.entity.CartItem;
import com.qualityguard.entity.CustomerOrder;
import com.qualityguard.entity.Product;
import com.qualityguard.entity.User;
import com.qualityguard.service.StoreService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {CartController.class, OrderController.class})
@AutoConfigureMockMvc(addFilters = false)
class CartOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StoreService storeService;

    @Test
    void addToCartShouldReturnCreated() throws Exception {
        User user = new User("Test User", "test@example.com", "password");
        Product product = new Product(
            "Laptop", "Test laptop",
            new BigDecimal("50000"), 10, "Electronics"
        );

        CartItem item = new CartItem(user, product, 2);

        when(storeService.addToCart(1L, 1L, 2))
            .thenReturn(item);

        String requestBody = """
            {
              "userId": 1,
              "productId": 1,
              "quantity": 2
            }
            """;

        mockMvc.perform(post("/api/cart/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    void getCartShouldReturnItems() throws Exception {
        User user = new User("Test User", "test@example.com", "password");
        Product product = new Product(
            "Laptop", "Test laptop",
            new BigDecimal("50000"), 10, "Electronics"
        );

        CartItem item = new CartItem(user, product, 2);

        when(storeService.getCart(1L))
            .thenReturn(List.of(item));

        mockMvc.perform(get("/api/cart/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].quantity").value(2));
    }

    @Test
    void removeCartItemShouldReturnSuccess() throws Exception {
        doNothing().when(storeService).removeCartItem(1L);

        mockMvc.perform(delete("/api/cart/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message")
                .value("Cart item removed"));

        verify(storeService).removeCartItem(1L);
    }

    @Test
    void checkoutShouldReturnOrder() throws Exception {
        User user = new User("Test User", "test@example.com", "password");
        CustomerOrder order = new CustomerOrder(
            user, new BigDecimal("100000")
        );

        when(storeService.checkout(1L)).thenReturn(order);

        mockMvc.perform(post("/api/orders/checkout/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalAmount").value(100000));
    }

    @Test
    void getOrdersShouldReturnOrderHistory() throws Exception {
        User user = new User("Test User", "test@example.com", "password");
        CustomerOrder order = new CustomerOrder(
            user, new BigDecimal("100000")
        );

        when(storeService.getOrders(1L))
            .thenReturn(List.of(order));

        mockMvc.perform(get("/api/orders/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].totalAmount").value(100000));
    }
}
