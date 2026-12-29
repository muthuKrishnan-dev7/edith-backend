package com.backend.Users.Seller;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Users.Seller.DTOs.EditProfile;
import com.backend.Users.Seller.DTOs.GetProfile;
import com.backend.Users.User.DTOs.LoginDTOs.RequestHardLogin;
import com.backend.Users.User.DTOs.RegisterDTOs.RegisterRequest;
import com.backend.Users.User.DTOs.UserResult;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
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
public class SellerController {

    @Value("${app.cookie.secure}") private boolean secure;
    @Value("${app.cookie.same-site}") private String sameSite;

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    //    ==================== StoreOwner register ✅ ====================
    @PostMapping("/register")
    public ResponseEntity<ApiResponseMsg> registerStoreOwner(@Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
        UserResult result = sellerService.registerStoreOwner(request);
        ResponseCookie cookie = ResponseCookie.from(
                        "admin_access_token",
                        result.token()
                )
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path("/")
                .maxAge(Duration.ofDays(30))
                .build();
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );
        return ResponseEntity.ok(new ApiResponseMsg(result.message()));
    }

    //    ==================== StoreOwner login ✅ ====================
    @PostMapping("/login")
    public ResponseEntity<ApiResponseMsg> loginStoreOwner(@Valid @RequestBody RequestHardLogin request, HttpServletResponse response) {
        UserResult result = sellerService.loginStoreOwner(request);
        ResponseCookie cookie = ResponseCookie.from(
                        "admin_access_token",
                        result.token()
                )
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path("/")
                .maxAge(Duration.ofHours(1))   // For testing purpose its 1 hour
                .build();
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );
        return ResponseEntity.ok(new ApiResponseMsg(result.message()));
    }

    //    ==================== StoreOwner Logout ✅ ====================
    @PostMapping("/logout")
    public ResponseEntity<ApiResponseMsg> logoutStoreOwner(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(
                        "admin_access_token",
                        ""
                )
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path("/")
                .maxAge(0)
                .build();
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );
        return ResponseEntity.ok(
                new ApiResponseMsg("Logged out successfully")
        );
    }

    //    ==================== StoreOwner Login Check ✅ ====================
    @GetMapping("/login-me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(Map.of("loggedIn", true, "name", authentication.getName()));
    }

    //    ==================== GetSeller Details ✅ ====================
    @GetMapping("/getProfile")
    public ResponseEntity<GetProfile> getProfile(){
        GetProfile profile = sellerService.getProfile();
        return ResponseEntity.ok().body(profile);

    }

    //    ==================== GetSeller Details ✅ ====================
    @PatchMapping("/editProfile")
    public ResponseEntity<ApiResponseMsg> editProfile(@Valid EditProfile request){
        ApiResponseMsg responseMsg = sellerService.editProfile(request);
        return ResponseEntity.ok().body(responseMsg);

    }


}
