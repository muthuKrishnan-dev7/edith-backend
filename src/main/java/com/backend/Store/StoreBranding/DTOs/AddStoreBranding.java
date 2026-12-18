package com.backend.Store.StoreBranding.DTOs;

public record AddStoreBranding(
        String metaTitle,
        String metaDescription,
        String primaryColor,
        String secondaryColor,
        String accentColor,
        String backgroundColor,
        String textPrimary,
        String textSecondary,
        String textInverse,
        String fontHeading,
        String fontBody,
        String fontAccent
) {
}
