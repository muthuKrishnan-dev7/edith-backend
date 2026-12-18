package com.backend.Users.User.DTOs;

public record VerifyResult(
        String token,
        LoginMeResponse response
) {}