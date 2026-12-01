package com.qualityguard.controller;

import com.qualityguard.dto.CartRequest;
import com.qualityguard.entity.CartItem;
import com.qualityguard.service.StoreService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final StoreService storeService;

    public CartController(StoreService storeService) {
        this.storeService = storeService;
    }

    @PostMapping("/add")
    public ResponseEntity<CartItem> addToCart(
            @Valid @RequestBody CartRequest request) {
        CartItem item = storeService.addToCart(
            request.userId(),
            request.productId(),
            request.quantity()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @GetMapping("/{userId}")
    public List<CartItem> getCart(@PathVariable Long userId) {
        return storeService.getCart(userId);
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<?> removeItem(
            @PathVariable Long itemId) {
        storeService.removeCartItem(itemId);
        return ResponseEntity.ok(
            Map.of("message", "Cart item removed")
        );
    }
}
