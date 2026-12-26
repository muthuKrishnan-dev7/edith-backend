package com.backend.Store.StorePolicy;

import com.backend.Store.StorePolicy.DTOs.ResponsePolicies;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/storepolicy")
@RequiredArgsConstructor
public class StorePolicyController {

    private final StorePolicyService storePolicyService;

    @GetMapping("/getPolicies")
    public ResponseEntity<ResponsePolicies> getPolicies(){
        return ResponseEntity.ok().body(storePolicyService.getPolicies());
    }

}
