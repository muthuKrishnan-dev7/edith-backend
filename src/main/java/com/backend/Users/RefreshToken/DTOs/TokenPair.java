package com.backend.Users.RefreshToken.DTOs;

public record TokenPair(
        String accessToken,
        String refreshToken) {}