package com.backend.Core.Config;

import com.backend.Core.Security.JwtAuthenticationFilter;
import com.backend.Store.Store.StoreRepo;
import com.backend.Core.TenantResolve.TenantResolverFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final StoreRepo storeRepo;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(StoreRepo storeRepo, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.storeRepo = storeRepo;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // ---------- Basic setup ----------
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ---------- Not logged in / dead token -> 401 ----------
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

                // ---------- Filters (order mukkiyam) ----------
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new TenantResolverFilter(storeRepo), JwtAuthenticationFilter.class)

                // ---------- Route rules (mela irukkura rule dhaan first) ----------
                .authorizeHttpRequests(auth -> auth

                        // ========== LOGIN VENUM (permitAll ku MUNNADI) ==========
                        .requestMatchers(
                                "/api/auth/me",
                                "/api/v1/public/auth/login-me"
                        ).authenticated()

                        // ========== PUBLIC (login vendaam) ==========
                        .requestMatchers(
                                // Seller auth
                                "/api/v1/admin/auth/**",
                                // User auth
                                "/api/v1/public/auth/**",
                                // Refresh token & logout
                                "/api/v1/token/public/**",
                                // Store config
                                "/api/store/storeConfig",
                                // Products
                                "/api/v1/public/product/**",
                                // Terms, contact & about
                                "/api/v1/public/storeprofile/getContact&About",
                                "/api/v1/public/storepolicy/getPolicies",
                                "/error"
                        ).permitAll()

                        // ========== OWNER MATTUM (Razorpay credentials) ==========
                        .requestMatchers("/api/v1/seller/payment-credentials/**")
                        .hasRole("STORE_OWNER")

                        // ========== OWNER + STAFF ==========
                        .requestMatchers(
                                // Product, attributes, orders ellam
                                "/api/v1/admin/**",
                                "/api/v1/seller/**",
                                // Category
                                "/api/category/getcategory",
                                "/api/category/getcategory&subcategory"
                        ).hasAnyRole("STORE_OWNER", "STORE_STAFF")

                        // ========== MEEDHI ELLAM LOGIN VENUM ==========
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}