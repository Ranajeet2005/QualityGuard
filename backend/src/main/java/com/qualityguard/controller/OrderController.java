package com.qualityguard.controller;

import com.qualityguard.entity.CustomerOrder;
import com.qualityguard.service.StoreService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final StoreService storeService;

    public OrderController(StoreService storeService) {
        this.storeService = storeService;
    }

    @PostMapping("/checkout/{userId}")
    public ResponseEntity<CustomerOrder> checkout(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
            storeService.checkout(userId)
        );
    }

    @GetMapping("/{userId}")
    public List<CustomerOrder> getOrders(
            @PathVariable Long userId) {
        return storeService.getOrders(userId);
    }
}
