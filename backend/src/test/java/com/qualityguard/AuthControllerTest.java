package com.qualityguard;

import com.qualityguard.controller.AuthController;
import com.qualityguard.dto.RegisterRequest;
import com.qualityguard.dto.LoginRequest;
import com.qualityguard.entity.User;
import com.qualityguard.service.AuthService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@WebMvcTest(AuthController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Test
    void registerShouldReturnCreated() throws Exception {

     User user = new User(
    "Ranajeet",
    "ranajeet.test@example.com",
    "encoded-password"
    );

    try {
    var idField = User.class.getDeclaredField("id");
    idField.setAccessible(true);
    idField.set(user, 1L);
    } catch (Exception e) {
    throw new RuntimeException(e);
    }

    when(authService.register(any(RegisterRequest.class)))
            .thenReturn(user);

    mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                 {
                      "name": "Ranajeet",
                      "email": "ranajeet.test@example.com",
                      "password": "Test@12345"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message")
                    .value("Registration successful"))
                .andExpect(jsonPath("$.email")
                    .value("ranajeet.test@example.com"));
    }

    @Test
    void loginShouldReturnSuccess() throws Exception {

        when(authService.login(any(LoginRequest.class)))
            .thenReturn("Login successful");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "email": "ranajeet.test@example.com",
                      "password": "Test@12345"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                    .value("Login successful"));
    }

    @Test
    void duplicateEmailShouldReturnConflict() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
            .thenThrow(new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email already registered"
            ));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Ranajeet",
                      "email": "ranajeet.test@example.com",
                      "password": "Test@12345"
                    }
                    """))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidLoginShouldReturnUnauthorized() throws Exception {

        when(authService.login(any(LoginRequest.class)))
            .thenThrow(new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            ));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "email": "ranajeet.test@example.com",
                      "password": "WrongPassword"
                    }
                    """))
                .andExpect(status().isUnauthorized());
    }
}
