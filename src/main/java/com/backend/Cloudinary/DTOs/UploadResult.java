package com.backend.Cloudinary.DTOs;

public record UploadResult(
        String url,
        String publicId,
        String resourceType) {}