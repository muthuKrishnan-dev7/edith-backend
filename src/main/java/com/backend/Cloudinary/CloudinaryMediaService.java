package com.backend.Cloudinary;

import com.backend.Cloudinary.DTOs.UploadResult;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryMediaService {

    private final Cloudinary cloudinary;

    // Upload one file. Same method for product, logo, favicon, banner, reel.
    // Only the folder name changes.
    public UploadResult upload(MultipartFile file, String folder) {
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", folder,
                            "resource_type", "auto"));

            return new UploadResult(
                    (String) result.get("secure_url"),
                    (String) result.get("public_id"),
                    (String) result.get("resource_type"));

        } catch (Exception e) {
            log.error("Cloudinary upload failed for file {}", file.getOriginalFilename(), e);
            throw new RuntimeException("Image upload failed. Please try again.");
        }
    }

    // Delete one file. It never throws, because it runs inside error handling.
    public void delete(String publicId, String resourceType) {
        try {
            Map<?, ?> result = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap("resource_type", resourceType));
            log.info("Cloudinary delete {} -> {}", publicId, result.get("result"));
        } catch (Exception e) {
            // If this happens, the file stays in Cloudinary. Clean it manually using this id.
            log.error("Could not delete Cloudinary file: {}", publicId, e);
        }
    }

    // Delete many files (used when product save fails)
    public void deleteAll(List<UploadResult> files) {
        for (UploadResult file : files) {
            delete(file.publicId(), file.resourceType());
        }
    }
}