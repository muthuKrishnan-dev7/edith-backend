package com.backend.Store.Store.DTOs.StoreConfig;

public record ResponseStoreProfile(
        String aboutDescription,
        String contactEmail,
        String contactPhone,
        String whatsappNumber,
        String instagramUrl,
        String facebookUrl,
        String xUrl,
        String youtubeUrl
) {
}
