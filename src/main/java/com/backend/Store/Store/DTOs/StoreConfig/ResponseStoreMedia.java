package com.backend.Store.Store.DTOs.StoreConfig;

public record ResponseStoreMedia(
        String label,
        String url,
        Integer sortOrder
) {
}
