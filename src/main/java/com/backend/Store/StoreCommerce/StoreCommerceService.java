package com.backend.Store.StoreCommerce;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Common.Services.StoreAccessService;
import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Exception.Custom.Store.StoreCommerceNotFoundException;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.StoreCommerce.DTOs.AddStoreCommerce;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

@Service
public class StoreCommerceService {

    private final StoreCommerceRepo storeCommerceRepo;
    private final StoreAccessService storeAccessService;

    public StoreCommerceService(StoreCommerceRepo storeCommerceRepo, StoreAccessService storeAccessService) {
        this.storeCommerceRepo = storeCommerceRepo;
        this.storeAccessService = storeAccessService;
    }

    public ApiResponseMsg addStoreCommerce(@Valid AddStoreCommerce request) {
        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);

        StoreCommerceEntity commerce = new StoreCommerceEntity();

        commerce.setStore(store);
        commerce.setWhatsappEnabled(request.WhatsappEnabled());
        commerce.setCurrencyCode(request.currencyCode());
        commerce.setCurrencySymbol(request.currencySymbol());
        commerce.setCodEnabled(request.codEnabled());
        commerce.setOnlinePaymentEnabled(request.onlinePaymentEnabled());
        commerce.setShippingChargeEnabled(request.shippingChargeEnabled());
        commerce.setShippingCharge(request.shippingCharge());
        commerce.setFreeShippingEnabled(request.freeShippingEnabled());
        commerce.setFreeShippingAbove(request.freeShippingAbove());
        commerce.setTaxEnabled(request.taxEnabled());
        commerce.setTaxName(request.taxName());
        commerce.setTaxPercentage(request.taxPercentage());
        commerce.setDeliveryMinDays(request.deliveryMinDays());
        commerce.setDeliveryMaxDays(request.deliveryMaxDays());
        commerce.setRefundEnabled(request.returnEnabled());
        commerce.setReturnWindowDays(request.returnWindowDays());
        commerce.setRefundEnabled(request.refundEnabled());
        commerce.setRefundProcessingDays(request.refundProcessingDays());
        storeCommerceRepo.save(commerce);
        return new ApiResponseMsg("Store Commerce added successfully");

    }


    public AddStoreCommerce getStoreCommerce() {

        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);

        StoreCommerceEntity commerce = storeCommerceRepo.findByStoreId(store.getId()).
                orElseThrow(StoreCommerceNotFoundException::new);

        return new AddStoreCommerce(
                commerce.getWhatsappEnabled(),
                commerce.getCurrencyCode(),
                commerce.getCurrencySymbol(),
                commerce.getCodEnabled(),
                commerce.getOnlinePaymentEnabled(),
                commerce.getShippingChargeEnabled(),
                commerce.getShippingCharge(),
                commerce.getFreeShippingEnabled(),
                commerce.getFreeShippingAbove(),
                commerce.getTaxEnabled(),
                commerce.getTaxName(),
                commerce.getTaxPercentage(),
                commerce.getDeliveryMinDays(),
                commerce.getDeliveryMaxDays(),
                commerce.getReturnEnabled(),
                commerce.getReturnWindowDays(),
                commerce.getRefundEnabled(),
                commerce.getRefundProcessingDays()
        );
    }


}
