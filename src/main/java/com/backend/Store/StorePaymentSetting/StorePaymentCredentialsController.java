package com.backend.Store.StorePaymentSetting;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Store.StorePaymentSetting.DTOs.RzpCreds;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/seller/payment-credentials")
@RequiredArgsConstructor
public class StorePaymentCredentialsController {

    private final StorePaymentCredentialsService service;

    @PutMapping("/add/edit")
    public ResponseEntity<Void> save(@Valid @RequestBody RzpCreds req) {
        Long storeId = TenantContext.getCurrentTenantId();
        service.save(storeId, req.keyId(), req.keySecret(), req.webhookSecret());
        return ResponseEntity.noContent().build();
    }

}
