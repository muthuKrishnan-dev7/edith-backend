package com.backend.Users.Seller.DTOs;

import jakarta.validation.constraints.NotBlank;

public record EditProfile(
        @NotBlank(message = "Name cannot be empty")
        String name

) {
}
