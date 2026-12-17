package com.ailayout.auth_service.auth;

import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.ailayout.auth_service.Repositories.RefreshTokenRepository;
import com.ailayout.auth_service.dto.AuthResponse;
import com.ailayout.auth_service.dto.AuthResult;
import com.ailayout.auth_service.dto.LoginRequest;
import com.ailayout.auth_service.dto.RegisterRequest;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenRepository refreshTokenRepository;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletResponse response) {

        AuthResult result = authService.register(request);

        addRefreshCookie(response, result.refreshToken());

        return result.authResponse();
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {
        AuthResult result = authService.login(request);
        addRefreshCookie(response, result.refreshToken());
        return result.authResponse();
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(
            @CookieValue(name = "refresh_token", required = false) String rawToken,

            HttpServletResponse response) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token missing");
        }

        AuthResult result = authService.refresh(rawToken);

        addRefreshCookie(
                response,
                result.refreshToken());

        return result.authResponse();
    }

    @PostMapping("/logout")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void logout(
        @CookieValue(
                name = "refresh_token",
                required = false
        )
        String rawToken,

        HttpServletResponse response
) {

    if (rawToken != null && !rawToken.isBlank()) {
        authService.logout(rawToken);
    }

    ResponseCookie cookie = ResponseCookie
            .from("refresh_token", "")
            .httpOnly(true)
            .secure(false) // true in production
            .sameSite("None")
            .path("/api/v1/auth")
            .maxAge(Duration.ZERO)
            .build();

    response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookie.toString()
    );
}

    private void addRefreshCookie(
            HttpServletResponse response,
            String refreshToken) {

        ResponseCookie cookie = ResponseCookie
                .from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(false)
                .sameSite("None")
                .path("/api/v1/auth")
                .maxAge(Duration.ofDays(30))
                .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString());
    }
}
