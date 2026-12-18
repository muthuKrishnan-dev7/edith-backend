package com.backend.Store.Store;

import com.backend.Common.Services.StoreAccessService;
import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Exception.Custom.Store.StoreBrandingNotFoundException;
import com.backend.Exception.Custom.Store.StoreCommerceNotFoundException;
import com.backend.Exception.Custom.Store.StorePolicyNotFoundException;
import com.backend.Exception.Custom.Store.StoreProfileNotFoundException;
import com.backend.Media.MediaEntity;
import com.backend.Media.MediaRepo;
import com.backend.Store.Store.DTOs.StoreConfig.*;
import com.backend.Store.StoreBranding.StoreBrandingEntity;
import com.backend.Store.StoreBranding.StoreBrandingRepo;
import com.backend.Store.StoreCommerce.StoreCommerceEntity;
import com.backend.Store.StoreCommerce.StoreCommerceRepo;
import com.backend.Store.StorePolicy.StorePolicyEntity;
import com.backend.Store.StorePolicy.StorePolicyRepo;
import com.backend.Store.StoreProfile.StoreProfileEntity;
import com.backend.Store.StoreProfile.StoreProfileRepo;
import com.backend.StoreCreation.StoreType.StoreTypeRepo;
import com.backend.StoreCreation.Themes.ThemeRepo;
import com.backend.Users.User.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class StoreService {

    private static final String DEFAULT_ROLE = "STORE_APPLICANT";

    private final StoreRepo repo;
    private final StoreAccessService storeAccessService;
    private final MediaRepo mediaRepo;
    private final StoreBrandingRepo storeBrandingRepo;
    private final StoreProfileRepo storeProfileRepo;
    private final StoreCommerceRepo storeCommerceRepo;
    private final StorePolicyRepo storePolicyRepo;
    private final ThemeRepo themeRepo;

    public StoreService(StoreRepo repo, StoreAccessService storeAccessService, MediaRepo mediaRepo, StoreBrandingRepo storeBrandingRepo, StoreProfileRepo storeProfileRepo, StoreCommerceRepo storeCommerceRepo, StorePolicyRepo storePolicyRepo, ThemeRepo themeRepo) {
        this.repo = repo;
        this.storeAccessService = storeAccessService;
        this.mediaRepo = mediaRepo;
        this.storeBrandingRepo = storeBrandingRepo;
        this.storeProfileRepo = storeProfileRepo;
        this.storeCommerceRepo = storeCommerceRepo;
        this.storePolicyRepo = storePolicyRepo;
        this.themeRepo = themeRepo;
    }


    @Transactional(readOnly = true)
    public GetStoreConfig getStoreConfig() {
        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);

        // 1. Media: oru query-la ellaa placements-um
        List<MediaEntity> mediaList =
                mediaRepo.findByStoreIdAndActiveTrueOrderByPlacementAscSortOrderAsc(tenantId);

        String logo = null;
        String favIcon = null;
        List<ResponseStoreMedia> storeMedia = new ArrayList<>();

        for (MediaEntity m : mediaList) {
            switch (m.getPlacement()) {
                case LOGO -> logo = m.getUrl();
                case FAVICON -> favIcon = m.getUrl();
                default -> storeMedia.add(new ResponseStoreMedia(
                        m.getPlacement().name(),     // BANNER, REEL, ABOUT_BANNER, ABOUT_REEL
                        m.getUrl(),
                        m.getSortOrder()));
            }
        }

        // 2. Ovvoru settings table: store_id primary key lookup
        StoreBrandingEntity b = storeBrandingRepo.findByStoreId(tenantId)
                .orElseThrow(StoreBrandingNotFoundException::new);
        StoreProfileEntity p = storeProfileRepo.findByStoreId(tenantId)
                .orElseThrow(StoreProfileNotFoundException::new);
        StoreCommerceEntity c = storeCommerceRepo.findByStoreId(tenantId)
                .orElseThrow(StoreCommerceNotFoundException::new);
        StorePolicyEntity pol = storePolicyRepo.findByStoreId(tenantId)
                .orElseThrow(StorePolicyNotFoundException::new);

        return new GetStoreConfig(
                store.getActive(),
                store.getTheme().getThemeName(),
                store.getStoreName(),
                logo,
                favIcon,
                storeMedia,
                new ResponseStoreBranding(
                        b.getPrimaryColor(), b.getSecondaryColor(), b.getAccentColor(), b.getBackgroundColor(),
                        b.getTextPrimary(), b.getTextSecondary(), b.getTextInverse(),
                        b.getFontHeading(), b.getFontBody(), b.getFontAccent(),
                        b.getMetaTitle(), b.getMetaDescription()),
                new ResponseStoreProfile(
                        p.getShortDescription(), p.getAboutDescription(),
                        p.getContactEmail(), p.getContactPhone(), p.getWhatsappNumber(),
                        p.getInstagramUrl(), p.getFacebookUrl(), p.getXUrl(), p.getYoutubeUrl(),
                        p.getAddressLine(), p.getCity(), p.getState(), p.getPostalCode(), p.getCountry(),
                        null,                     // supportDays: table-la column illa
                        p.getSupportHours()),
                new ResponseStoreCommerce(
                        c.getWhatsappEnabled(),
                        c.getCurrencyCode(),
                        c.getCurrencySymbol()),
                new ResponseStorePolicy(pol.getPrivacyPolicy(), pol.getTermsPolicy())
        );
    }


}
