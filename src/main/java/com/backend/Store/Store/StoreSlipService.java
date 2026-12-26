package com.backend.Store.Store;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Store.Store.DTOs.StoreSlipInfo;
import com.backend.Store.StoreProfile.StoreProfileRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StoreSlipService {

    private final StoreRepo storeRepo;
    private final StoreProfileRepo storeProfileRepo;

    @Transactional(readOnly = true)
    public StoreSlipInfo getSlipInfo() {
        long storeId = TenantContext.requireTenantId();

        var store = storeRepo.findById(storeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Store not found"));
        var profile = storeProfileRepo.findByStoreId(storeId).orElse(null);

        if (profile == null)
            return new StoreSlipInfo(store.getStoreName(), "", "", "", "");

        return new StoreSlipInfo(
                store.getStoreName(),
                text(profile.getContactPhone()),
                text(profile.getContactEmail()),
                text(profile.getAddressLine()),
                text(profile.getPincode()));
    }

    private String text(String value) {
        return value == null ? "" : value;
    }
}