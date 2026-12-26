package com.backend.Store.Store.DTOs;

public record StoreSlipInfo(
        String name, String phone, String email,
        String addressLine1, String pincode
) {}
