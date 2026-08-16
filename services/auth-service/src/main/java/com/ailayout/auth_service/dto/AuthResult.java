package com.ailayout.auth_service.dto;

public record AuthResult(
        AuthResponse authResponse,
        String refreshToken
) {}
