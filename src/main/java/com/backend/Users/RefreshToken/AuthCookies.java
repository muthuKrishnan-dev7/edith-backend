package com.backend.Users.RefreshToken;

import com.backend.Users.RefreshToken.DTOs.UserType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class AuthCookies {

    @Value("${app.cookie.secure}")
    private boolean secure;
    @Value("${app.cookie.same-site}")
    private String sameSite;
    @Value("${app.refresh.expiration}")
    private long refreshMs;

    private static final String REFRESH_PATH = "/api/v1/public/token";

    public void set(HttpServletResponse res, UserType type, String access, String refresh) {
        Duration age = Duration.ofMillis(refreshMs);
        add(res, prefix(type) + "_access_token", access, "/", age);
        add(res, prefix(type) + "_refresh_token", refresh, path(type), age);
    }

    public void clear(HttpServletResponse res, UserType type) {
        add(res, prefix(type) + "_access_token", "", "/", Duration.ZERO);
        add(res, prefix(type) + "_refresh_token", "", path(type), Duration.ZERO);
    }

    private String prefix(UserType type) {
        return type == UserType.SELLER ? "admin" : "store";
    }

    private String path(UserType type) {
        return type == UserType.SELLER ? "/api/v1/token/admin" : "/api/v1/token/public";
    }

    private void add(HttpServletResponse res, String name, String value,
                     String path, Duration age) {
        res.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(name, value)
                .httpOnly(true).secure(secure).sameSite(sameSite)
                .path(path).maxAge(age).build().toString());
    }
}

