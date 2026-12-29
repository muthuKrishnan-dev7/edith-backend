package com.backend.Users.User;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Common.DTOs.OtpResponse;
import com.backend.Core.Security.JwtService;
import com.backend.Store.Store.StoreRepo;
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
public class UserController {

    @Value("${app.cookie.secure}") private boolean secure;
    @Value("${app.cookie.same-site}") private String sameSite;

    private final UserService serv;
    private final JwtService jwtService;

    public UserController(UserService serv, JwtService jwtService, StoreRepo storeRepo) {
        this.serv = serv;
        this.jwtService = jwtService;
    }

//  ======================= LOGIN / REGISTER WITH PHONE & OTP =======================
    @PostMapping("/send-otp")
    public ResponseEntity<OtpSendResponse> sendOtp(@Valid @RequestBody RequestPhoneLogin request) {
        return ResponseEntity.ok(serv.sendOtp(request));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<LoginMeResponse> verifyOtp(
            @Valid @RequestBody RequestVerifyOtp request, HttpServletResponse response) {

        VerifyResult result = serv.verifyOtp(request);

        ResponseCookie cookie = ResponseCookie.from("store_access_token", result.token())
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path("/")
                .maxAge(Duration.ofDays(30))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(result.response());
    }

//    ======================= Hard Register User =======================
    @PostMapping("/register")
    public ResponseEntity<ApiResponseMsg> registerUser(@Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
        UserResult result = serv.registerUser(request);
        ResponseCookie cookie = ResponseCookie.from(
                        "store_access_token",
                        result.token()
                )
                .httpOnly(true)
                .secure(false) // Its allows only share the JWT via Https, so May need false when its run local
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(30))
                .build();
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );
        return ResponseEntity.ok(new ApiResponseMsg(result.message()));
    }

//    ======================= Hard Login User =======================
    @PostMapping("/login")
    public ResponseEntity<ApiResponseMsg> loginUser(@Valid @RequestBody RequestHardLogin request, HttpServletResponse response) {
        UserResult result = serv.loginUser(request);
        ResponseCookie cookie = ResponseCookie.from(
                        "store_access_token",
                        result.token()
                )
                .httpOnly(true)
                .secure(false) // Its allows only share the JWT via Https, so May need false when its run local
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(30))
                .build();
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );
        return ResponseEntity.ok(new ApiResponseMsg(result.message()));
    }

//    ======================= Logout User =======================
    @PostMapping("/logout")
    public ResponseEntity<ApiResponseMsg> logoutUser(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(
                        "store_access_token",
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

//    ======================= LOGIN-ME =======================
    @GetMapping("/login-me")
    public ResponseEntity<LoginMeResponse> me(
            @CookieValue(name = "store_access_token", required = false) String token) {
        return ResponseEntity.ok(serv.currentUser(token));
    }


}
