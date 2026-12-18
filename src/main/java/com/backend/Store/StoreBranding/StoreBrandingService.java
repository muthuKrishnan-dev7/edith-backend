package com.backend.Store.StoreBranding;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Common.Services.StoreAccessService;
import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Exception.Custom.Store.StoreBrandingNotFoundException;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.StoreBranding.DTOs.AddStoreBranding;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreBrandingService {

    private final StoreBrandingRepo brandingRepo;
    private final StoreAccessService storeAccessService;

    public StoreBrandingService(StoreBrandingRepo brandingRepo, StoreAccessService storeAccessService) {
        this.brandingRepo = brandingRepo;
        this.storeAccessService = storeAccessService;
    }

    @Transactional
    public ApiResponseMsg addBranding(@Valid AddStoreBranding request) {

        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);

        StoreBrandingEntity brand = new StoreBrandingEntity();
        brand.setStore(store);
        brand.setMetaTitle(request.metaTitle());
        brand.setMetaDescription(request.metaDescription());
        brand.setPrimaryColor(request.primaryColor());
        brand.setSecondaryColor(request.secondaryColor());
        brand.setAccentColor(request.accentColor());
        brand.setBackgroundColor(request.backgroundColor());
        brand.setTextPrimary(request.textPrimary());
        brand.setTextSecondary(request.textSecondary());
        brand.setTextInverse(request.textInverse());
        brand.setFontHeading(request.fontHeading());
        brand.setFontBody(request.fontBody());
        brand.setFontAccent(request.fontAccent());
        brandingRepo.save(brand);

        return new ApiResponseMsg("Store brand created successfully");
    }

    public AddStoreBranding getBranding() {
        Long tenantId = TenantContext.requireTenantId();
        StoreBrandingEntity brand = brandingRepo.findByStoreId(tenantId)
                .orElseThrow(StoreBrandingNotFoundException::new);
        return new AddStoreBranding(
                brand.getMetaTitle(),
                brand.getMetaDescription(),
                brand.getPrimaryColor(),
                brand.getSecondaryColor(),
                brand.getAccentColor(),
                brand.getBackgroundColor(),
                brand.getTextPrimary(),
                brand.getTextSecondary(),
                brand.getTextInverse(),
                brand.getFontHeading(),
                brand.getFontBody(),
                brand.getFontAccent()
        );
    }
}
