package com.ailayout.auth_service.dto;

public record AuthResponse(
        String accessToken,
        long expiresIn
) {}