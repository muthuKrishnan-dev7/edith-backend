package com.backend.Store.Store.DTOs.GetStore;

public record ResponseStoreBranding(

        String primaryColor,
        String secondaryColor,
        String accentColor,
        String backgroundColor,
        String textPrimary,
        String textSecondary,
        String textInverse,
        String fontHeading,
        String fontBody,
        String fontAccent,

        String logoUrl,
        String metaTitle,
        String metaDescription

) {
}
