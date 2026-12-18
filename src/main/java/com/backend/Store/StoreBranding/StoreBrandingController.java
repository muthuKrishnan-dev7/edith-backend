package com.backend.Store.StoreBranding;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Store.StoreBranding.DTOs.AddStoreBranding;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/storebranding")
public class StoreBrandingController {

    private final StoreBrandingService brandingService;

    public StoreBrandingController(StoreBrandingService brandingService) {
        this.brandingService = brandingService;
    }

    @PostMapping("/addStroeBranding")
    public ResponseEntity<ApiResponseMsg> addBranding(@Valid AddStoreBranding request){
        ApiResponseMsg response = brandingService.addBranding(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getStoreBranding")
    public ResponseEntity<AddStoreBranding> getBranding(){
        AddStoreBranding brand = brandingService.getBranding();
        return ResponseEntity.ok().body(brand);
    }

}
