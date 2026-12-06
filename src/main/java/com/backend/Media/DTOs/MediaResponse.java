package com.backend.Media.DTOs;

import com.backend.Media.Enums.MediaPlacement;
import com.backend.Media.Enums.MediaType;

public record MediaResponse(
        Long id,
        MediaPlacement placement,
        MediaType mediaType,
        String title,
        String url,
        Integer sortOrder) {
}