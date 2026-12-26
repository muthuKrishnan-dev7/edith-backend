package com.backend.Orders.DTOs.RequestOrder;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RequestAddress(
        @NotBlank(message = "Name is required.") String recipientName,
        @NotBlank(message = "Address label is required.") String label,
        @NotBlank @Pattern(regexp = "\\d{10}", message = "Invalid phone.") String phone,
        @Pattern(regexp = "^$|\\d{10}", message = "Invalid alternate phone.") String alternatePhone,
        @Email String email,
        @NotBlank String addressLine1,
        String addressLine2,
        @NotBlank String city,
        @NotBlank String district,
        @NotBlank String state,
        @NotBlank @Pattern(regexp = "\\d{6}", message = "Invalid pincode.") String pincode,
        @NotBlank String country
) {
}
