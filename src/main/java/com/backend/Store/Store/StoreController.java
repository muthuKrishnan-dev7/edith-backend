package com.backend.Store.Store;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Store.Store.DTOs.StoreConfig.GetStoreConfig;
import com.backend.Store.Store.DTOs.StoreSlipInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService serv;
    private final StoreSlipService storeSlipService;

//    ============================== Store Config ==============================
    @GetMapping("/storeConfig")
    public ResponseEntity<GetStoreConfig> getStoreConfig(){
        GetStoreConfig theme = serv.getStoreConfig();
        return ResponseEntity.ok().body(theme);
    }

    @GetMapping("/store-info")
    public StoreSlipInfo storeInfo() {
        return storeSlipService.getSlipInfo();
    }


}
