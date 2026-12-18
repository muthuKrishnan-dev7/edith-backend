package com.backend.Store.Store;

import com.backend.Store.Store.DTOs.StoreConfig.GetStoreConfig;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/store")
public class StoreController {

    private final StoreService serv;

    public StoreController(StoreService serv) {
        this.serv = serv;
    }

//    ============================== Store Config ==============================
    @GetMapping("/storeConfig")
    public ResponseEntity<GetStoreConfig> getStoreConfig(){
        GetStoreConfig theme = serv.getStoreConfig();
        return ResponseEntity.ok().body(theme);
    }

}
