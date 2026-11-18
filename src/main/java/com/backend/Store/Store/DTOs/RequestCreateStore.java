package com.backend.Store.Store.DTOs;

public record RequestCreateStore(
        String storeDomain,
        String storeName,
        Long storeType,
        Long themeKey
) {
}
