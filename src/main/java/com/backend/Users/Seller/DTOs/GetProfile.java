package com.backend.Users.Seller.DTOs;

import java.time.LocalDateTime;

public record GetProfile(
        String name,
        String email,
        String phone,
        String role,
        Boolean verified,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
