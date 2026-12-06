package com.backend.Media;

import com.backend.Cloudinary.CloudinaryMediaService;
import com.backend.Cloudinary.DTOs.UploadResult;
import com.backend.Common.Services.StoreAccessService;
import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Media.DTOs.MediaResponse;
import com.backend.Media.Enums.MediaPlacement;
import com.backend.Media.Enums.MediaType;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class MediaService {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;    // 5 MB
    private static final long MAX_VIDEO_SIZE = 30 * 1024 * 1024;   // 30 MB

    private final StoreAccessService storeAccessService;
    private final CloudinaryMediaService cloudinaryMediaService;
    private final MediaRepo mediaRepo;
    private final StoreRepo storerepo;

//    ======================================= ADD MEDIA ======================================

    public MediaResponse uploadMedia(MultipartFile file, String placementText,
                                     Integer sortOrder, String title) {

        Long tenantId = TenantContext.requireTenantId();

        // 1. String -> enum
        MediaPlacement placement = MediaPlacement.from(placementText);

        // 2. Slot decide
        int slot = (placement.getMaxSlots() == 1 || sortOrder == null) ? 1 : sortOrder;
        if (slot < 1 || slot > placement.getMaxSlots()) {
            throw new IllegalArgumentException(
                    placement.name() + " allows slots 1 to " + placement.getMaxSlots());
        }

        // 3. Upload-ku munnadi file check
        checkFile(file, placement.getType());

        StoreEntity store = storeAccessService.requireActive(tenantId);

        // 4. Cloudinary upload
        String folder = "stores/" + store.getId() + "/" + placement.name().toLowerCase();
        UploadResult uploaded = cloudinaryMediaService.upload(file, folder);

        try {
            // 5. Slot already irundha replace, illana new row
            MediaEntity media = mediaRepo
                    .findByStoreIdAndPlacementAndSortOrder(store.getId(), placement, slot)
                    .orElseGet(MediaEntity::new);

            String oldPublicId = media.getPublicId();

            media.setStore(store);
            media.setPlacement(placement);
            media.setMediaType(placement.getType());
            media.setSortOrder(slot);
            media.setTitle(title == null || title.isBlank() ? null : title.trim());
            media.setUrl(uploaded.url());
            media.setPublicId(uploaded.publicId());
            mediaRepo.save(media);

            // 6. DB save aaiduchu, ippo old file delete pannalaam
            if (oldPublicId != null) {
                cloudinaryMediaService.delete(oldPublicId, resourceTypeOf(placement.getType()));
            }

            return new MediaResponse(media.getId(), placement, placement.getType(),
                    media.getTitle(), media.getUrl(), slot);

        } catch (RuntimeException e) {
            // DB fail aana, ippo upload panna file-ai delete pannu
            cloudinaryMediaService.delete(uploaded.publicId(), uploaded.resourceType());
            throw e;
        }
    }

    private String resourceTypeOf(MediaType type) {
        return type == MediaType.IMAGE ? "image" : "video";
    }

    private void checkFile(MultipartFile file, MediaType type) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file.");
        }
        String contentType = file.getContentType();

        if (type == MediaType.IMAGE) {
            if (!Set.of("image/jpeg", "image/png", "image/webp").contains(contentType)) {
                throw new IllegalArgumentException("Only JPG, PNG and WEBP images are allowed.");
            }
            if (file.getSize() > MAX_IMAGE_SIZE) {
                throw new IllegalArgumentException("Image must be 5 MB or less.");
            }
        } else {
            if (!"video/mp4".equals(contentType)) {
                throw new IllegalArgumentException("Only MP4 videos are allowed.");
            }
            if (file.getSize() > MAX_VIDEO_SIZE) {
                throw new IllegalArgumentException("Video must be 30 MB or less.");
            }
        }
    }


//    ======================================= GET MEDIA ======================================

    public List<MediaResponse> getMedia(String placementText) {
        Long storeId = TenantContext.requireTenantId();
        MediaPlacement placement = MediaPlacement.from(placementText);

        return mediaRepo.findByStoreIdAndPlacementOrderBySortOrder(storeId, placement)
            .stream()
            .map(m -> new MediaResponse(m.getId(), m.getPlacement(), m.getMediaType(),
                    m.getTitle(), m.getUrl(), m.getSortOrder()))
            .toList();
    }

}