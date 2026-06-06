package com.quickpos.domain.auth.dto;

public record RegisterRequest(
        String firstName,
        String lastName,
        String email,
        String password,
        String businessName
) {}