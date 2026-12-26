package com.backend.Shopping.Address;

import com.backend.Shopping.Address.DTOs.RequestAddress;
import com.backend.Shopping.Address.DTOs.ResponseAddress;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/user-address")
@RequiredArgsConstructor
public class UserAddressController {

    private final UserAddressService userAddressService;


    //    ======================== Create New Address - ✅ ========================
    @PostMapping("/create-address")
    public ResponseEntity<String> createAddress(@Valid @RequestBody RequestAddress request){
        String message = userAddressService.createAddress(request);
        return ResponseEntity.ok().body(message);
    }

    //    ======================== Create New Address - ✅ ========================
    @GetMapping("/get-addresses")
    public ResponseEntity<List<ResponseAddress>> getAddresses(){
        List<ResponseAddress> addresses = userAddressService.getAddresses();
        return ResponseEntity.ok().body(addresses);
    }

}
