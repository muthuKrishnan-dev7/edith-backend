package com.backend.Users.User;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Common.DTOs.OtpResponse;
import com.backend.Core.Security.JwtService;
import com.backend.Store.Store.StoreRepo;
import com.backend.Users.RefreshToken.AuthCookies;
import com.backend.Users.RefreshToken.DTOs.UserType;
import com.backend.Users.User.DTOs.*;
import com.backend.Users.User.DTOs.LoginDTOs.RequestHardLogin;
import com.backend.Users.User.DTOs.LoginDTOs.RequestPhoneLogin;
import com.backend.Users.User.DTOs.RegisterDTOs.RegisterRequest;
import com.backend.Users.User.DTOs.RegisterDTOs.RequestPhoneRegister;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/public/auth")
@RequiredArgsConstructor
public class UserController {

    @Value("${app.cookie.secure}") private boolean secure;
    @Value("${app.cookie.same-site}") private String sameSite;

    private final UserService serv;
    private final AuthCookies authCookies;


//  ======================= LOGIN / REGISTER WITH PHONE & OTP =======================
    @PostMapping("/send-otp")
    public ResponseEntity<OtpSendResponse> sendOtp(@Valid @RequestBody RequestPhoneLogin request) {
        return ResponseEntity.ok(serv.sendOtp(request));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<LoginMeResponse> verifyOtp(
            @Valid @RequestBody RequestVerifyOtp request, HttpServletResponse response) {
        VerifyResult result = serv.verifyOtp(request);
        authCookies.set(response, UserType.CUSTOMER, result.token(), result.refreshToken());
        return ResponseEntity.ok(result.response());
    }


//    ======================= Hard Register User =======================
     @PostMapping("/register")
     public ResponseEntity<ApiResponseMsg> registerUser(
             @Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
         UserResult result = serv.registerUser(request);
         authCookies.set(response, UserType.CUSTOMER, result.token(), result.refreshToken());
         return ResponseEntity.ok(new ApiResponseMsg(result.message()));
     }

//    ======================= Hard Login User ======================
    @PostMapping("/login")
    public ResponseEntity<ApiResponseMsg> loginUser(
            @Valid @RequestBody RequestHardLogin request, HttpServletResponse response) {
        UserResult result = serv.loginUser(request);
        authCookies.set(response, UserType.CUSTOMER, result.token(), result.refreshToken());
        return ResponseEntity.ok(new ApiResponseMsg(result.message()));
    }

//    ======================= LOGIN-ME =======================
    @GetMapping("/login-me")
    public ResponseEntity<LoginMeResponse> me(
            @CookieValue(name = "store_access_token", required = false) String token) {
        return ResponseEntity.ok(serv.currentUser(token));
    }


}
