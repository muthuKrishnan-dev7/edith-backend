package com.backend.Users.Seller;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Users.RefreshToken.AuthCookies;
import com.backend.Users.RefreshToken.DTOs.UserType;
import com.backend.Users.RefreshToken.RefreshTokenService;
import com.backend.Users.Seller.DTOs.EditProfile;
import com.backend.Users.Seller.DTOs.GetProfile;
import com.backend.Users.User.DTOs.LoginDTOs.RequestHardLogin;
import com.backend.Users.User.DTOs.RegisterDTOs.RegisterRequest;
import com.backend.Users.User.DTOs.UserResult;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/auth")
@RequiredArgsConstructor
public class SellerController {

    private final SellerService sellerService;
    private final RefreshTokenService refreshTokenService;
    private final AuthCookies authCookies;

//    ================================ StoreOwner Register ✅ ================================
    @PostMapping("/register")
    public ResponseEntity<ApiResponseMsg> registerStoreOwner(
            @Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
        UserResult result = sellerService.registerStoreOwner(request);
        authCookies.set(response, UserType.SELLER, result.token(), result.refreshToken());
        return ResponseEntity.ok(new ApiResponseMsg(result.message()));
    }

//    ================================ StoreOwner Login ✅ ================================
    @PostMapping("/login")
    public ResponseEntity<ApiResponseMsg> loginStoreOwner(
            @Valid @RequestBody RequestHardLogin request, HttpServletResponse response) {
        UserResult result = sellerService.loginStoreOwner(request);
        authCookies.set(response, UserType.SELLER, result.token(), result.refreshToken());
        return ResponseEntity.ok(new ApiResponseMsg(result.message()));
    }

//    ================================ StoreOwner Login Check ✅ ================================
    @GetMapping("/login-me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(Map.of("loggedIn", true, "name", authentication.getName()));
    }

//    ================================ GetSeller Details ✅ ================================
    @GetMapping("/getProfile")
    public ResponseEntity<GetProfile> getProfile(){
        GetProfile profile = sellerService.getProfile();
        return ResponseEntity.ok().body(profile);

    }

//    ================================ GetSeller Details ✅ ================================
    @PatchMapping("/editProfile")
    public ResponseEntity<ApiResponseMsg> editProfile(@Valid EditProfile request){
        ApiResponseMsg responseMsg = sellerService.editProfile(request);
        return ResponseEntity.ok().body(responseMsg);

    }


}
