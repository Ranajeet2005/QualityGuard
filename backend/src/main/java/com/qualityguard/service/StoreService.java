package com.qualityguard.service;

import com.qualityguard.entity.*;
import com.qualityguard.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class StoreService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartRepository;
    private final CustomerOrderRepository orderRepository;

    public StoreService(ProductRepository productRepository,
                        UserRepository userRepository,
                        CartItemRepository cartRepository,
                        CustomerOrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
    }

    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    public List<Product> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }

    public Product addProduct(Product product) {
        if (product.getPrice() == null ||
            product.getPrice().compareTo(BigDecimal.ZERO) <= 0 ||
            product.getStock() == null || product.getStock() < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Invalid price or stock"
            );
        }
        return productRepository.save(product);
    }

    public CartItem addToCart(Long userId, Long productId, Integer quantity) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "User not found"
            ));

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Product not found"
            ));

        if (quantity == null || quantity < 1) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Quantity must be at least 1"
            );
        }

        if (product.getStock() == null || product.getStock() < quantity) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Insufficient stock"
            );
        }

        CartItem item = cartRepository
            .findByUserIdAndProductId(userId, productId)
            .orElse(new CartItem(user, product, 0));

        if (item.getQuantity() + quantity > product.getStock()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Insufficient stock"
            );
        }

        item.setQuantity(item.getQuantity() + quantity);
        return cartRepository.save(item);
    }

    public List<CartItem> getCart(Long userId) {
        return cartRepository.findByUserId(userId);
    }

    public void removeCartItem(Long itemId) {
        if (!cartRepository.existsById(itemId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Cart item not found"
            );
        }
        cartRepository.deleteById(itemId);
    }

    @Transactional
    public CustomerOrder checkout(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "User not found"
            ));

        List<CartItem> items = cartRepository.findByUserId(userId);

        if (items.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Cart is empty"
            );
        }

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : items) {
            Product product = productRepository.findById(
                item.getProduct().getId()
            ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Product not found"
            ));

            if (product.getStock() < item.getQuantity()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient stock for " + product.getName()
                );
            }

            total = total.add(
                product.getPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity())
                )
            );

            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }

        CustomerOrder order = orderRepository.save(
            new CustomerOrder(user, total)
        );

        cartRepository.deleteAll(items);
        return order;
    }

    public List<CustomerOrder> getOrders(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }
}