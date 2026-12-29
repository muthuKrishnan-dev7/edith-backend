package com.backend.Core.TenantResolve;

import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.XSlf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

@Slf4j
public class TenantResolverFilter extends OncePerRequestFilter {

    // Header sent by the Next.js server (server-to-server calls have no Origin)
    private static final String STORE_DOMAIN_HEADER = "X-Store-Domain";

    // Only letters, digits, dots and hyphens are allowed in a store domain
    private static final Pattern VALID_HOST =
            Pattern.compile("^[a-z0-9]([a-z0-9.-]{0,251}[a-z0-9])?$");

    private final StoreRepo storeRepository;

    public TenantResolverFilter(StoreRepo storeRepository) {
        this.storeRepository = storeRepository;
    }

    private static final Set<String> SKIP_PATHS = Set.of(
//            ========== AUTH API PATHS ==========
            "/api/store/store-info",
//            ========== AUTH API PATHS ==========
            "/api/v1/admin/auth/**",
//            ========== PRODUCT API PATHS ==========
            "/api/v1/admin/product/**",
//            ========== ATTRIBUTES API PATHS ==========
            "/api/v1/admin/color/**",
            "/api/v1/admin/material/**",
            "/api/v1/admin/subcategory/**",
            "/api/category/getcategory",
            "/api/category/getcategory&subcategory",
//            ========== MEDIA API PATHS ==========
            "/api/v1/admin/media/**",
//            ========== PRODUCT API PATHS ==========
            "/api/v1/admin/order/**"
    );

    // Admin panel origins (host:port, no scheme). Compared with the browser Origin.
    private static final Set<String> PLATFORM_HOSTS = Set.of(
            "localhost:5173",
            "edith-adminpanel.vercel.app",
            "localhost:3001"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return "OPTIONS".equalsIgnoreCase(request.getMethod())
                || uri.startsWith("/api/v1/admin/")
                || SKIP_PATHS.contains(uri);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            String storeDomain;   // hostname only, used to find the store

            String headerValue = request.getHeader(STORE_DOMAIN_HEADER);

            if (headerValue != null && !headerValue.isBlank()) {
                // 1. Call from the Next.js server
                storeDomain = normalizeHost(headerValue);

            } else {
                // 2. Browser call: Origin (POST), illana X-Forwarded-Host (GET via proxy)
                String origin = request.getHeader("Origin");
                String hostWithPort;

                if (origin != null && !origin.isBlank()) {
                    hostWithPort = extractDomain(origin);
                } else {
                    String forwarded = request.getHeader("X-Forwarded-Host");
                    hostWithPort = (forwarded == null || forwarded.isBlank())
                            ? null
                            : forwarded.split(",")[0].trim().toLowerCase();
                }

                if (hostWithPort == null) {
                    writeError(response, 400, "Store domain is missing");
                    return;
                }

                // Admin panel: store lookup is skipped
                if (PLATFORM_HOSTS.contains(hostWithPort)) {
                    chain.doFilter(request, response);
                    return;
                }

                storeDomain = normalizeHost(hostWithPort);
                log.info("hostWithPort={}, storeDomain={}", hostWithPort, storeDomain);
            }

            if (!VALID_HOST.matcher(storeDomain).matches()) {
                writeError(response, 400, "Invalid store domain");
                return;
            }

            Optional<StoreEntity> store =
                    storeRepository.findByStoreDomainAndActiveTrue(storeDomain);

            if (store.isEmpty()) {
                if (storeRepository.existsByStoreDomain(storeDomain)) {
                    // the store exists but is switched off
                    writeJson(response, 403,
                            "{\"error\":\"Store is inactive\",\"code\":\"STORE_INACTIVE\"}");
                } else {
                    writeError(response, 404, "Store not found");
                }
                return;
            }

            TenantContext.setCurrentTenantId(store.get().getId());
            chain.doFilter(request, response);

        } finally {
            TenantContext.clear();
        }
    }

    // "https://Kadai.com:3000" -> "kadai.com:3000" (host:port, lowercase)
    private String extractDomain(String origin) {
        try {
            URI uri = URI.create(origin);
            String host = uri.getHost();
            if (host == null) return null;
            int port = uri.getPort();
            return (port == -1 ? host : host + ":" + port).toLowerCase();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // "http://Kadai.localhost:3000/x" -> "kadai.localhost"
    private String normalizeHost(String raw) {
        String value = raw.trim().toLowerCase().replaceFirst("^https?://", "");
        int slash = value.indexOf('/');
        if (slash != -1) value = value.substring(0, slash);
        return value.replaceAll(":\\d+$", "");
    }

    private void writeError(HttpServletResponse response, int status, String message)
            throws IOException {
        writeJson(response, status, "{\"error\":\"" + message + "\"}");
    }

    private void writeJson(HttpServletResponse response, int status, String json)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(json);
    }
}