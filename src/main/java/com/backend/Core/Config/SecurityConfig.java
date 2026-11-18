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
                                "/api/auth/seller/login",
                                "/api/auth/seller/register",
                                "/api/auth/seller/logout",
//                              ========== USER AUTH API PATHS ==========
                                "/api/auth/user/easyRegister",
                                "/api/auth/user/easyLogin",
                                "/api/auth/user/register",  // Hard Register
                                "/api/auth/user/login",  // Hard Login
                                "/api/auth/user/logout",
//                               ========== STORE CONFIG API ==========
                                "/api/store/config",
//                               ========== PRODUCT API PATHS ==========
                                "/api/user-product/getAllProduct",
                                "/api/user-product/getProductById/{productId}",
                                "/api/user-product/getCategories",
                                "/error").permitAll()

                        .requestMatchers(
                                "/api/store/storeCreation")
                        .hasRole("STORE_APPLICANT")

                        .requestMatchers(
//                              ========== PRODUCT API PATHS ==========
                                "/api/product/form-options",
                                "/api/product/addProduct",
                                "/api/product/editProduct",
                                "/api/product/getAllProduct",
                                "/api/product/getProductById",
                                "/api/product/deleteVariant",
                                "/api/product/deleteProduct",
//                              ========== ATTRIBUTES API PATHS ==========
                                "/api/subcategory/addsubcategory",
                                "/api/category/getcategory",
                                "/api/category/getcategory&subcategory",
                                "/api/color/add-color",
                                "/api/color/get-color",
                                "/api/color/delete-color",
                                "/api/material/add-material",
                                "/api/material/get-material",
                                "/api/material/delete-material"
                               )
                        .hasAnyRole("STORE_OWNER", "STORE_STAFF")
                                .anyRequest().authenticated()
                );

        return http.build();
    }
}