package com.backend.Store.Store.DTOs.StoreConfig;

public record ResponseStoreProfile(
        String shortDescription,
        String aboutDescription,
        String contactEmail,
        String contactPhone,
        String whatsappNumber,
        String instagramUrl,
        String facebookUrl,
        String xUrl,
        String youtubeUrl,
        String addressLine,
        String city,
        String state,
        String postalCode,
        String country,
        String supportDays,
        String supportHours
) {
}
