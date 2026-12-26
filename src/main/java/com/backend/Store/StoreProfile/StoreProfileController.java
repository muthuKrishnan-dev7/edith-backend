package com.backend.Store.StoreProfile;

import com.backend.Store.StoreProfile.DTOs.ResponseStoreAboutAndContact;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/storeprofile")
@RequiredArgsConstructor
public class StoreProfileController {

    private final StoreProfileService storeProfileService;

    @GetMapping("/getContact&About")
    public ResponseEntity<ResponseStoreAboutAndContact> getAboutContact(){
        return ResponseEntity.ok().body(storeProfileService.getAboutContact());
    }


}
