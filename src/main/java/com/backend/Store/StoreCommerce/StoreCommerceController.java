package com.backend.Store.StoreCommerce;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Store.StoreCommerce.DTOs.AddStoreCommerce;
import jakarta.validation.Valid;
import okhttp3.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/storeCommerce")
public class StoreCommerceController {

    private final StoreCommerceService storeCommerceService;

    public StoreCommerceController(StoreCommerceService storeCommerceService) {
        this.storeCommerceService = storeCommerceService;
    }

    @PostMapping("/addStoreCommerce")
    public ResponseEntity<ApiResponseMsg> addStoreCommerce(@Valid AddStoreCommerce request){
        ApiResponseMsg response = storeCommerceService.addStoreCommerce(request);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/getStoreCommerce")
    public ResponseEntity<AddStoreCommerce> getStoreCommerce(){
        AddStoreCommerce commerce = storeCommerceService.getStoreCommerce();
        return ResponseEntity.ok().body(commerce);
    }

}
