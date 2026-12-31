package com.backend.Users.User.DTOs;

public record UserResult(
        String token,
        String refreshToken,
        String message
) {}