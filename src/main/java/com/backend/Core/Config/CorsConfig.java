package com.backend.Core.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",                // LOCAL ADMIN_PANEL LINK
                "https://edith-adminpanel.vercel.app",  // LIVE ADMIN_PANEL LINK
                "http://localhost:3000",                // LOCAL STORE_FRONTEND
                "http://192.168.68.112:3000",           // LOCAL LAPTOP IPv4
                "https://testkadai.shop",               // Sample store -1
                "https://akshaboutique.shop"            // LiveStore - 1
        ));
        config.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));
        config.setAllowedHeaders(List.of(
                "Content-Type",
                "Authorization",
                "Accept",
                "Idempotency-Key",
                "X-App"
        ));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);   // preflight result 1 hour cache aagum

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}