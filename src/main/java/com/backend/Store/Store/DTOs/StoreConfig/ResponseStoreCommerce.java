package com.backend.Store.Store.DTOs.StoreConfig;


public record ResponseStoreCommerce(
        Boolean whatsappEnabled,
        String currencyCode,
        String currencySymbol
) {
}
