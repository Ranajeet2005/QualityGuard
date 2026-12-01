package com.qualityguard.controller;

import com.qualityguard.dto.RegisterRequest;
import com.qualityguard.dto.LoginRequest;
import com.qualityguard.entity.User;
import com.qualityguard.service.AuthService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "message", "Registration successful",
                "userId", user.getId(),
                "name", user.getName(),
                "email", user.getEmail()
            )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(
            Map.of("message", authService.login(request))
        );
    }
}
