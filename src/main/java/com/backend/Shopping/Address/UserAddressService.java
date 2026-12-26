package com.backend.Shopping.Address;

import com.backend.Common.Services.StoreAccessService;
import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Exception.Custom.User.UserNotFoundException;
import com.backend.Shopping.Address.DTOs.RequestAddress;
import com.backend.Shopping.Address.DTOs.ResponseAddress;
import com.backend.Store.Store.StoreEntity;
import com.backend.Users.User.UserEntity;
import com.backend.Users.User.UserRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserAddressService {

    private final UserAddressRepo userAddressRepo;
    private final StoreAccessService storeAccessService;
    private final UserRepo userRepo;


    //    ======================== Create New Address - ✅ ========================
    public String createAddress(@Valid RequestAddress request) {

        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        UserEntity user = userRepo.findByIdAndStore_Id(userId, tenantId).orElseThrow(UserNotFoundException::new);

        UserAddressEntity addressEntity = new UserAddressEntity();
        addressEntity.setStore(store);
        addressEntity.setUser(user);
        addressEntity.setName(request.recipientName());
        if (request.addressLabel() == null ||
                request.addressLabel().isBlank()) {
            throw new IllegalArgumentException(
                    "Address label is required"
            );
        }
        AddressLabel label;
        try {
            label = AddressLabel.valueOf(
                    request.addressLabel().trim().toUpperCase()
            );
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid address label"
            );
        }
        addressEntity.setLabel(label);
        addressEntity.setPhone(request.phone());
        addressEntity.setAlternatePhone(request.alternatePhone());
        addressEntity.setEmail(request.email());
        addressEntity.setAddressLine1(request.addressLine1());
        addressEntity.setAddressLine2(request.addressLine2());
        addressEntity.setCity(request.city());
        addressEntity.setDistrict(request.district());
        addressEntity.setState(request.state());
        addressEntity.setPincode(request.pincode());
        addressEntity.setCountry(request.country());
        userAddressRepo.save(addressEntity);

        return ("Address saved successfully");

    }

    //    ======================== Get Addresses - ✅ ========================
    public List<ResponseAddress> getAddresses() {

        Long tenantId = TenantContext.requireTenantId();
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        List<UserAddressEntity> addressEntity = userAddressRepo.findByUserIdAndStoreId(userId, tenantId);

        return addressEntity.stream()
                .map(address -> new ResponseAddress(
                        address.getId(),
                        address.getLabel().name(),
                        address.getName(),
                        address.getPhone(),
                        address.getAlternatePhone(),
                        address.getEmail(),
                        address.getAddressLine1(),
                        address.getAddressLine2(),
                        address.getCity(),
                        address.getDistrict(),
                        address.getState(),
                        address.getPincode(),
                        address.getCountry()
                ))
                .toList();
    }



}
