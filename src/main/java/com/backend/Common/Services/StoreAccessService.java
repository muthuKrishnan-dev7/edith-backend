package com.backend.Common.Services;

import com.backend.Exception.Custom.Store.StoreInactiveException;
import com.backend.Exception.Custom.Store.StoreNotFoundException;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import org.springframework.stereotype.Service;

@Service
public class StoreAccessService {

    private final StoreRepo storeRepo;

    public StoreAccessService(StoreRepo storeRepo) {
        this.storeRepo = storeRepo;
    }

//  ============================== Find the store Active / Inactive - ✅ ==============================
    public boolean isStoreActive(Long tenantId) {
        return storeRepo.existsByIdAndActiveTrue(tenantId);
    }

//  ============================== Find the store & check Active/Inactive - ✅ ==============================
    public StoreEntity requireActive(Long tenantId) {
        StoreEntity store = storeRepo.findById(tenantId)
                .orElseThrow(StoreNotFoundException::new);

        if (!store.getActive()) {
            throw new StoreInactiveException();
        }
        return store;
    }

}
