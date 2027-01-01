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
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )

                // ---------- Filters (order mukkiyam) ----------
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new TenantResolverFilter(storeRepo), JwtAuthenticationFilter.class)

                // ---------- Route rules ----------
                .authorizeHttpRequests(auth -> auth
                        // /me login venum (permitAll ku MUNNADI irukkanum)
                        .requestMatchers("/api/auth/me").authenticated()

                        .requestMatchers(
//                               ========== SELLER AUTH API PATHS ==========
                                "/api/v1/admin/auth/**",
//                              ========== USER AUTH API PATHS ==========
                                "/api/v1/public/auth/**",
//                               ========== STORE CONFIG API ==========
                                "/api/store/storeConfig",
//                               ========== PRODUCT API PATHS ==========
                                "/api/v1/public/product/**",  // new type
//                               ========== TERMS & CONTACT & ABOUT API PATHS ==========
                                "/api/v1/public/storeprofile/getContact&About",
                                "/api/v1/public/storepolicy/getPolicies",
                                "/error").permitAll()

                        .requestMatchers(
//                              ========== RAZORPAY CREDENTIALS API PATHS ==========
                                "/api/v1/seller/payment-credentials/add/edit",
//                              ========== PRODUCT API PATHS ==========
                                "/api/v1/admin/product/**",
//                              ========== ATTRIBUTES API PATHS ==========
                                "/api/v1/admin/color/**",
                                "/api/v1/admin/material/**",
                                "/api/v1/admin/subcategory/**",
                                "/api/category/getcategory",
                                "/api/category/getcategory&subcategory",
//                              ========== ADMIN ORDER API PATHS ==========
                               "/api/v1/admin/order/**"
                               )
                        .hasAnyRole("STORE_OWNER", "STORE_STAFF")
                                .anyRequest().authenticated()
                );

        return http.build();
    }
}