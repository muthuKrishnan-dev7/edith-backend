package com.backend.Products.Catalog.Material;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Common.Services.StoreAccessService;
import com.backend.Exception.Custom.Product.MaterialNotFoundException;
import com.backend.Products.Catalog.Material.DTOs.RequestMaterial;
import com.backend.Products.Catalog.Material.DTOs.ResponseMaterial;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import com.backend.Core.TenantResolve.TenantContext;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaterialService {

    private final MaterialRepo repo;
    private final StoreRepo storeRepo;
    private final StoreAccessService storeAccessService;

    public MaterialService(MaterialRepo repo, StoreRepo storeRepo, StoreAccessService storeAccessService) {
        this.repo = repo;
        this.storeRepo = storeRepo;
        this.storeAccessService = storeAccessService;
    }


//  ============================== Add Material Method - ✅ ==============================

    public ApiResponseMsg addMaterial(RequestMaterial request) {
        Long tenantId = TenantContext.getCurrentTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);
        MaterialEntity material = new MaterialEntity();
        material.setStore(store);
        material.setMaterialName(request.materialName());
        repo.save(material);
        return new ApiResponseMsg("Material Added successfully");
    }


//  ============================== GetAll Material Method - ✅ ==============================

    public List<ResponseMaterial> getMaterial() {
        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);
        List<MaterialEntity> materials = repo.findByStore_IdAndActiveTrue(store.getId());
        return materials.stream()
                .map(m->new ResponseMaterial(m.getId(), m.getMaterialName()))
                .toList();
    }


//  ============================== Delete Material Method - ✅ ==============================

    public ApiResponseMsg deleteMaterial(Long id) {
        MaterialEntity material = repo.findById(id).orElseThrow(MaterialNotFoundException::new);
        material.setActive(false);
        repo.save(material);
        return new ApiResponseMsg("Material successfully deleted.");
    }

}
