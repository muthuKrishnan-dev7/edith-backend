package com.backend.Users.Seller;

import com.backend.Core.Security.JwtService;
import com.backend.Exception.Custom.Common.InvalidCredentialsException;
import com.backend.Exception.Custom.Seller.EmailAlreadyExistsException;
import com.backend.Exception.Custom.Seller.PhoneAlreadyExistsException;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import com.backend.Users.Role.RoleEntity;
import com.backend.Users.Role.RoleRepo;
import com.backend.Users.User.DTOs.LoginDTOs.RequestHardLogin;
import com.backend.Users.User.DTOs.RegisterDTOs.RegisterRequest;
import com.backend.Users.User.DTOs.UserResult;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class SellerService {

    private static final String DEFAULT_ROLE = "STORE_OWNER";

    private final SellerRepo sellerRepo;
    private final PasswordEncoder passwordEncoder;
    private final StoreRepo storeRepo;
    private final RoleRepo roleRepo;
    private final JwtService jwtService;

    public SellerService(SellerRepo sellerRepo, PasswordEncoder passwordEncoder, StoreRepo storeRepo, RoleRepo roleRepo, JwtService jwtService) {
        this.sellerRepo = sellerRepo;
        this.passwordEncoder = passwordEncoder;
        this.storeRepo = storeRepo;
        this.roleRepo = roleRepo;
        this.jwtService = jwtService;
    }

    //    ==================== StoreOwner Register ✅ ====================
    @Transactional
    public UserResult registerStoreOwner(RegisterRequest request) {

        String email = request.email().trim().toLowerCase();

        if (sellerRepo.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        } else if (sellerRepo.existsByPhone(request.phone())) {
            throw new PhoneAlreadyExistsException();
        }

        RoleEntity role = roleRepo.findByRole(DEFAULT_ROLE)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        SellerEntity newSeller = new SellerEntity();
        newSeller.setName(request.name());
        newSeller.setEmail(email);
        newSeller.setPhone(request.phone());
        newSeller.setPassword(passwordEncoder.encode(request.password()));
        newSeller.setRole(role);
        newSeller.setVerified(false);
        sellerRepo.save(newSeller);

        StoreEntity store = new StoreEntity();
        store.setSeller(newSeller);
        store.setActive(false);
        storeRepo.save(store);

        newSeller.setStore(store);
        store.setStoreCode(generateStoreCode(newSeller.getId(), store.getId()));

        String token = jwtService.generateToken(newSeller.getId(), role.getRole());

        return new UserResult(token, "StoreOwner registered successfully");
    }

    public static String generateStoreCode(Long sellerId, Long storeId) {
        return String.format("STORE-%d-%d", sellerId, storeId);
    }

    //    ==================== StoreOwner Login ✅ ====================
    public UserResult loginStoreOwner(RequestHardLogin request) {

        String username = request.username().trim();
        if (username.contains("@")) {
            username = username.toLowerCase();
        }

        Optional<SellerEntity> user = username.contains("@")
                ? sellerRepo.findByEmail(username)
                : sellerRepo.findByPhone(username);

        SellerEntity seller = user
                .filter(s -> passwordEncoder.matches(request.password(), s.getPassword()))
                .orElseThrow(InvalidCredentialsException::new);

        String token = jwtService.generateToken(seller.getId(), seller.getRole().getRole());

        return new UserResult(token, "Login successful by storeOwner.");
    }

}
