package com.backend.Store.StoreProfile;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Store.StoreProfile.DTOs.ResponseStoreAboutAndContact;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StoreProfileService {

    private final StoreProfileRepo storeProfileRepo;

    public ResponseStoreAboutAndContact getAboutContact() {

        long tenantId = TenantContext.requireTenantId();

        StoreProfileEntity profile = storeProfileRepo.findByStoreId(tenantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Store profile not found"));

        return new ResponseStoreAboutAndContact(
                profile.getContactPhone(),
                profile.getContactEmail(),
                profile.getWhatsappNumber(),
                profile.getInstagramUrl(),
                profile.getFacebookUrl(),
                profile.getXUrl(),
                profile.getYoutubeUrl(),
                profile.getLocationUrl(),
                profile.getAboutDescription(),
                profile.getAddressLine(),
                profile.getCity(),
                profile.getDistrict(),
                profile.getState(),
                profile.getPincode(),
                profile.getCountry(),
                profile.getSupportDays(),
                profile.getSupportHours()
        );
    }

}
