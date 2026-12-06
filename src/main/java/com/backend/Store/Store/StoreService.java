package com.backend.Store.Store;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Exception.Custom.Store.StoreInactiveException;
import com.backend.Exception.Custom.Store.StoreNotFoundException;
import com.backend.Exception.Custom.User.UserNotFoundException;
import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Store.Store.DTOs.GetStore.ResponseStoreBranding;
import com.backend.Store.Store.DTOs.GetStore.ResponseStoreCommerce;
import com.backend.Store.Store.DTOs.GetStore.ResponseStoreProfile;
import com.backend.Store.Store.DTOs.GetStore.ResponseStoreTheme;
import com.backend.Store.StoreBranding.StoreBrandingEntity;
import com.backend.Store.Store.DTOs.RequestCreateStore;
import com.backend.Store.StoreBranding.StoreBrandingRepo;
import com.backend.Store.StoreCommerce.StoreCommerceEntity;
import com.backend.Store.StoreCommerce.StoreCommerceRepo;
import com.backend.Store.StoreProfile.StoreProfileEntity;
import com.backend.Store.StoreProfile.StoreProfileRepo;
import com.backend.StoreCreation.StoreType.StoreTypeEntity;
import com.backend.StoreCreation.StoreType.StoreTypeRepo;
import com.backend.StoreCreation.Themes.ThemeRepo;
import com.backend.Users.User.UserEntity;
import com.backend.Users.User.UserRepo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class StoreService {

    private static final String DEFAULT_ROLE = "STORE_APPLICANT";

    private final StoreRepo repo;
    private final StoreTypeRepo storeTypeRepo;
    private final UserRepo userRepo;
    private final ThemeRepo themeRepo;
    private final StoreBrandingRepo storeBrandingRepo;
    private final StoreProfileRepo storeProfileRepo;
    private final StoreCommerceRepo storeCommerceRepo;

    public StoreService(StoreRepo repo, StoreTypeRepo storeTypeRepo, ThemeRepo themeRepo, UserRepo userRepo, StoreProfileRepo profileRepo, StoreBrandingRepo storeBrandingRepo, StoreProfileRepo storeProfileRepo, StoreCommerceRepo storeCommerceRepo) {
        this.repo = repo;
        this.storeTypeRepo = storeTypeRepo;
        this.userRepo = userRepo;
        this.themeRepo = themeRepo;
        this.storeBrandingRepo = storeBrandingRepo;
        this.storeProfileRepo = storeProfileRepo;
        this.storeCommerceRepo = storeCommerceRepo;
    }

//    //    ===== Create Store =====
//    @Transactional
//    public ApiResponseMsg createStore(RequestCreateStore request) {
//
//        Long userId = (Long) SecurityContextHolder
//                .getContext()
//                .getAuthentication()
//                .getPrincipal();
//        UserEntity applicant = userRepo.findById(userId)
//                .orElseThrow(UserNotFoundException::new);
//        if (!"STORE_APPLICANT".equals(applicant.getRole().getRole())) {
//            throw new RuntimeException("User is not a store applicant");
//        }
//
//        StoreEntity store = new StoreEntity();
//        store.setStoreDomain(request.storeDomain());
//        store.setUser(applicant);
//        StoreTypeEntity storeType = storeTypeRepo.findById(request.storeType())
//                .orElseThrow(()->new RuntimeException("Store Type not exist"));
//        store.setStoreType(storeType);
//        store.setActive(true);
//        repo.save(store);
//        String storeCode = String.format(
//                "ST%03d",
//                store.getId()
//        );
//        store.setStoreCode(storeCode);
//
//        return new ApiResponseMsg(
//                "Store created successfully"
//        );
//    }
//
//
////    ======================= Store Config =======================
//    @Transactional(readOnly = true)
//    public ResponseStoreTheme getStoreConfig() {
//
//        Long storeId = TenantContext.getCurrentTenantId();
//        StoreEntity store = repo.findById(storeId)
//                .orElseThrow(StoreNotFoundException::new);
//
//        if (!store.getActive()) {
//            throw new StoreInactiveException();
//        }
//        if (store.getValidUntil() == null || store.getValidUntil().isBefore(LocalDate.now())) {
//            throw new StoreInactiveException();
//        }
//
//        StoreBrandingEntity branding = storeBrandingRepo.findById(storeId)
//                .orElseThrow(() -> new IllegalStateException("Branding not configured for store " + storeId));
//
//        StoreProfileEntity profile = storeProfileRepo.findById(storeId)
//                .orElseThrow(() -> new IllegalStateException("Profile not configured for store " + storeId));
//
//        StoreCommerceEntity commerce = storeCommerceRepo.findById(storeId)
//                .orElseThrow(() -> new IllegalStateException("Commerce settings not configured for store " + storeId));
//
//        //  Response build
//        return new ResponseStoreTheme(
//                store.getId(),
//                store.getTheme().getThemeName(),
//                store.getStoreName(),
//
//                new ResponseStoreBranding(
//                        branding.getPrimaryColor(),
//                        branding.getSecondaryColor(),
//                        branding.getAccentColor(),
//                        branding.getBackgroundColor(),
//                        branding.getTextPrimary(),
//                        branding.getTextSecondary(),
//                        branding.getTextInverse(),
//                        branding.getFontHeading(),
//                        branding.getFontBody(),
//                        branding.getFontAccent(),
//                        branding.getLogoUrl(),
//                        branding.getMetaTitle(),
//                        branding.getMetaDescription()
//                ),
//
//                new ResponseStoreProfile(
//                        profile.getShortDescription(),
//                        profile.getAboutDescription(),
//                        profile.getContactEmail(),
//                        profile.getContactPhone(),
//                        profile.getWhatsappNumber(),
//                        profile.getInstagramUrl(),
//                        profile.getFacebookUrl(),
//                        profile.getXUrl(),
//                        profile.getYoutubeUrl(),
//                        profile.getAddressLine(),
//                        profile.getCity(),
//                        profile.getState(),
//                        profile.getPostalCode(),
//                        profile.getCountry(),
//                        profile.getSupportHours()
//                ),
//
//                new ResponseStoreCommerce(
//                        commerce.getCurrencyCode(),
//                        commerce.getCurrencySymbol()
//                )
//        );
//    }


}
