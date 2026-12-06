package com.backend.Products.Catalog.Color;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Common.Services.StoreAccessService;
import com.backend.Exception.Custom.Product.ColorNotFoundException;
import com.backend.Products.Catalog.Color.DTOs.RequestColor;
import com.backend.Products.Catalog.Color.DTOs.ResponseColor;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import com.backend.Core.TenantResolve.TenantContext;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ColorService {

    private final ColorRepo repo;
    private final StoreRepo storeRepo;
    private final StoreAccessService storeAccessService;

    public ColorService(ColorRepo repo, StoreRepo storeRepo, StoreAccessService storeAccessService) {
        this.repo = repo;
        this.storeRepo = storeRepo;
        this.storeAccessService = storeAccessService;
    }

//  ============================== Add Color Method - ✅ ==============================

    public ApiResponseMsg addColor(RequestColor request) {
        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);

        ColorEntity color = new ColorEntity();
        color.setStore(store);
        color.setName(request.colorName());
        color.setHexCode(request.hexCode());
        repo.save(color);
        return new ApiResponseMsg("Color added successfully.");
    }


//  ============================== Get All Color Method - ✅ ==============================

    public List<ResponseColor> getColor() {
        Long tenantId = TenantContext.requireTenantId();
        List<ColorEntity> colors = repo.findByStore_IdAndActiveTrue(tenantId);
        return colors.stream()
                .map(color -> new ResponseColor(
                        color.getId(),
                        color.getName(),
                        color.getHexCode()
                )).toList();
    }


//  ============================== Delete Color Method - ✅ ==============================

    public ApiResponseMsg deleteColor(Long id) {
        ColorEntity color = repo.findById(id).orElseThrow(ColorNotFoundException::new);
        color.setActive(false);
        repo.save(color);
        return new ApiResponseMsg("Color deleted successfully.");
    }
}
