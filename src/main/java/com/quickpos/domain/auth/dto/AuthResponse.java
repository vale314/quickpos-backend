package com.quickpos.domain.auth.dto;

public record AuthResponse(
        String token,
        String email
) {}