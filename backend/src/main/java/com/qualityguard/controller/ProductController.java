package com.qualityguard.controller;

import com.qualityguard.entity.Product;
import com.qualityguard.service.StoreService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final StoreService storeService;

    public ProductController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public List<Product> getProducts() {
        return storeService.getProducts();
    }

    @GetMapping("/search")
    public List<Product> searchProducts(
            @RequestParam String keyword) {
        return storeService.searchProducts(keyword);
    }

    @PostMapping
    public ResponseEntity<Product> addProduct(
            @RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(storeService.addProduct(product));
    }
}
