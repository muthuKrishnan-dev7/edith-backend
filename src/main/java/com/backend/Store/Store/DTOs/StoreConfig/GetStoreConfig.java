package com.backend.Store.Store.DTOs.StoreConfig;

import java.util.List;

public record GetStoreConfig(
        Boolean storeStatus,
        String themeKey,
        String storeName,
        String logo,
        String favIcon,
        List<ResponseStoreMedia> storeMedia,
        ResponseStoreBranding storeBranding,
        ResponseStoreProfile storeProfile,
        ResponseStoreCommerce storeCommerce,
        ResponseStorePolicy storePolicy

) {
}
