package com.backend.Users.RefreshToken;

import com.backend.Core.Security.JwtService;
import com.backend.Store.Store.StoreEntity;
import com.backend.Users.RefreshToken.DTOs.TokenPair;
import com.backend.Users.RefreshToken.DTOs.UserType;
import com.backend.Users.Seller.SellerRepo;
import com.backend.Users.User.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepo repo;
    private final JwtService jwtService;
    private final UserRepo userRepo;
    private final SellerRepo sellerRepo;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.refresh.expiration}")
    private long expirationMs;

    @Transactional
    public String create(Long userId, UserType userType, StoreEntity store) {
        return save(userId, userType, store, UUID.randomUUID().toString(),
                LocalDateTime.now().plus(Duration.ofMillis(expirationMs)));
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public TokenPair rotate(String token) {
        RefreshTokenEntity old = repo.findByTokenHash(hash(token))
                .orElseThrow(this::unauthorized);

        if (old.isRevoked()) {            // reuse
            repo.revokeFamily(old.getFamilyId());
            throw unauthorized();
        }
        if (old.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw unauthorized();
        }

        old.setRevoked(true);
        String refresh = save(old.getUserId(), old.getUserType(), old.getStore(),
                old.getFamilyId(), old.getExpiresAt());

        String role = switch (old.getUserType()) {
            case CUSTOMER -> userRepo.findById(old.getUserId())
                    .orElseThrow(this::unauthorized).getRole().getRole();
            case SELLER -> sellerRepo.findById(old.getUserId())
                    .orElseThrow(this::unauthorized).getRole().getRole();
        };
        String access = jwtService.generateToken(old.getUserId(), role);
        return new TokenPair(access, refresh);
    }

    @Transactional
    public void revoke(String token) {
        repo.findByTokenHash(hash(token))
                .ifPresent(t -> repo.revokeFamily(t.getFamilyId()));
    }

    private String save(Long userId, UserType userType, StoreEntity store,
                        String familyId, LocalDateTime expiresAt) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshTokenEntity e = new RefreshTokenEntity();
        e.setUserId(userId);
        e.setStore(store);
        e.setFamilyId(familyId);
        e.setTokenHash(hash(token));
        e.setExpiresAt(expiresAt);
        e.setUserType(userType);
        repo.save(e);
        return token;
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

}
