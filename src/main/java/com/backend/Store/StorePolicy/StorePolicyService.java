package com.backend.Store.StorePolicy;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Store.StorePolicy.DTOs.ResponsePolicies;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StorePolicyService {

    private final StorePolicyRepo storePolicyRepo;

    public ResponsePolicies getPolicies() {
        Long tenantId = TenantContext.requireTenantId();
        StorePolicyEntity storePolicy = storePolicyRepo.findByStoreId(tenantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Store policies not found"));

        return new ResponsePolicies(
                storePolicy.getPrivacyPolicy(),
                storePolicy.getReturnAndRefund(),
                storePolicy.getShippingPolicy(),
                storePolicy.getTermsAndConditions()
        );
    }

}
