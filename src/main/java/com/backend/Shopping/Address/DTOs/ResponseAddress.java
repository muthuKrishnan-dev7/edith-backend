package com.backend.Shopping.Address.DTOs;

public record ResponseAddress(
        Long addressId,
        String addressLabel,
        String recipientName,
        String phone,
        String alternatePhone,  // Optional ---
        String email,           // Optional ---
        String addressLine1,
        String addressLine2,
        String city,
        String district,
        String state,
        String pincode,
        String country
) {}
