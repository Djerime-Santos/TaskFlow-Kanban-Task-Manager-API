package com.gestor.tarefas.gestor.de.tarefas.controllers;

import com.gestor.tarefas.gestor.de.tarefas.dtos.LoginRequest;
import com.gestor.tarefas.gestor.de.tarefas.dtos.RegisterRequest;
import com.gestor.tarefas.gestor.de.tarefas.dtos.TokenResponse;
import com.gestor.tarefas.gestor.de.tarefas.dtos.UserResponse;
import com.gestor.tarefas.gestor.de.tarefas.model.User;
import com.gestor.tarefas.gestor.de.tarefas.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @Value("${app.jwt.expiration-minutes:60}")
    private long expirationMinutes;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request.name(), request.email(), request.password());

        UserResponse response = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request.email(), request.password());

        TokenResponse response = new TokenResponse(
                token,
                "Bearer",
                expirationMinutes * 60
        );

        return ResponseEntity.ok(response);
    }
}
