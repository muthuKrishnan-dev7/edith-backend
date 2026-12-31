package com.backend.Users.RefreshToken;

import com.backend.Users.RefreshToken.DTOs.TokenPair;
import com.backend.Users.RefreshToken.DTOs.UserType;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/token")
@RequiredArgsConstructor
public class RefreshTokenController {

    private final RefreshTokenService refreshService;
    private final AuthCookies authCookies;

    @PostMapping("/public/refresh-token")
    public ResponseEntity<Void> refresh(
            @CookieValue(name = "store_refresh_token", required = false) String token,
            HttpServletResponse response) {

        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        TokenPair pair = refreshService.rotate(token);
        authCookies.set(response, UserType.CUSTOMER, pair.accessToken(), pair.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/public/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "store_refresh_token", required = false) String token,
            HttpServletResponse response) {

        if (token != null) {
            refreshService.revoke(token);
        }
        authCookies.clear(response, UserType.CUSTOMER);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admin/refresh-token")
    public ResponseEntity<Void> adminRefresh(
            @CookieValue(name = "admin_refresh_token", required = false) String token,
            HttpServletResponse response) {
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        TokenPair pair = refreshService.rotate(token);
        authCookies.set(response, UserType.SELLER, pair.accessToken(), pair.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admin/logout")
    public ResponseEntity<Void> adminLogout(
            @CookieValue(name = "admin_refresh_token", required = false) String token,
            HttpServletResponse response) {
        if (token != null) {
            refreshService.revoke(token);
        }
        authCookies.clear(response, UserType.SELLER);
        return ResponseEntity.noContent().build();
    }

}