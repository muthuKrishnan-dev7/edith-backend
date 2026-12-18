package com.backend.Users.User.DTOs;

public record LoginMeResponse(
        boolean loggedIn,
        String name,
        String phone,
        String email,
        boolean verified
) {
}
