package com.backend.Users.User.DTOs;

public record VerifyResult(
        String token,
        String refreshToken,
        LoginMeResponse response
) {}