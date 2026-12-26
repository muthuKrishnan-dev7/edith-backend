package com.backend.Store.StorePaymentSetting.DTOs;

public record RzpCreds(
        String keyId,
        String keySecret,
        String webhookSecret
) {}
