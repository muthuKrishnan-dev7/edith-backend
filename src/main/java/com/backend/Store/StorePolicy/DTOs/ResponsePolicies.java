package com.backend.Store.StorePolicy.DTOs;

public record ResponsePolicies(
        String privacyPolicy,
        String returnAndRefund,
        String shippingPolicy,
        String termsAndConditions
) {}
