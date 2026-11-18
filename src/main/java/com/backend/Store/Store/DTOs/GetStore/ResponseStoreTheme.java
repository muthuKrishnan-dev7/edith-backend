package com.backend.Store.Store.DTOs.GetStore;

public record ResponseStoreTheme(
        Long storeId,
        String themeKey,
        String storeName,
        ResponseStoreBranding storeBranding,
        ResponseStoreProfile storeProfile,
        ResponseStoreCommerce storeCommerce
//        ResponseStorePolicy storePolicy  // --- Do Later for dedicated pages
) {
}
