package com.otel.yonetim.controller;

import com.otel.yonetim.dto.AuthDtos.*;
import com.otel.yonetim.security.CustomUserDetails;
import com.otel.yonetim.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "01. Kimlik Doğrulama (JWT)", description = "Giriş, misafir kaydı ve oturum profili")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "JWT ile giriş yap")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "Yeni misafir hesabı oluştur")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Oturum açmış kullanıcının profilini getir")
    public ResponseEntity<UserProfileResponse> me(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(authService.getCurrentProfile(user));
    }
}
