package com.backend.Store.Store;

import com.backend.Global_DTOs.ApiResponseMsg;
import com.backend.Store.Store.DTOs.GetStore.ResponseStoreTheme;
import com.backend.Store.Store.DTOs.RequestCreateStore;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/store")
public class StoreController {

    private final StoreService serv;

    public StoreController(StoreService serv) {
        this.serv = serv;
    }

//      ============================== Store Creation ==============================
    @PostMapping("/storeCreation")
    public ResponseEntity<ApiResponseMsg> createStore(@RequestBody RequestCreateStore request) {
        ApiResponseMsg response = serv.createStore(
                request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

//    ============================== Store Config ==============================
    @GetMapping("/config")
    public ResponseEntity<ResponseStoreTheme> getStoreConfig(){
        ResponseStoreTheme theme = serv.getStoreConfig();
        return ResponseEntity.ok().body(theme);
    }

}
