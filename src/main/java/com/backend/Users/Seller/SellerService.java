package com.backend.Users.Seller;

import com.backend.Core.Security.JwtService;
import com.backend.Users.Role.RoleEntity;
import com.backend.Users.Role.RoleRepo;
import com.backend.Users.User.DTOs.LoginDTOs.RequestHardLogin;
import com.backend.Users.User.DTOs.RegisterDTOs.RegisterRequest;
import com.backend.Users.User.DTOs.UserResult;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class SellerService {

    private static final String DEFAULT_ROLE = "STORE_APPLICANT";
    private static final String DEFAULT_ROLE2 = "STORE_OWNER";

    private final SellerRepo sellerRepo;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepo roleRepo;
    private final JwtService jwtService;

    public SellerService(SellerRepo sellerRepo, PasswordEncoder passwordEncoder, RoleRepo roleRepo, JwtService jwtService) {
        this.sellerRepo = sellerRepo;
        this.passwordEncoder = passwordEncoder;
        this.roleRepo = roleRepo;
        this.jwtService = jwtService;
    }

    public UserResult storeAdminRegister(RegisterRequest request) {

        SellerEntity newSeller = new SellerEntity();
        newSeller.setName(request.name());
        newSeller.setEmail(request.email());
        newSeller.setPhone(request.phone());
        newSeller.setPassword(passwordEncoder.encode(request.password()));
        RoleEntity role = roleRepo.findByRole(DEFAULT_ROLE).orElseThrow(()-> new RuntimeException("Role not found"));
        newSeller.setRole(role);
        newSeller.setVerified(false);
        sellerRepo.save(newSeller);

        String token = jwtService.generateToken(
                newSeller.getId(),
                newSeller.getRole().getRole()
        );

        return new UserResult(
                token,
                "StoreOwner Registerd successfull"
        );

    }

    public UserResult loginStoreOwner(RequestHardLogin request) {
        String username = request.username();
        Optional<SellerEntity> user = username.contains("@")
                ? sellerRepo.findByEmail(username)
                : sellerRepo.findByPhone(username);

        SellerEntity existingUser = user.orElseThrow(
                () -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), existingUser.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtService.generateToken(
                existingUser.getId(),
                existingUser.getRole().getRole()
        );

        return new UserResult(token, "Login successful by storeOwner.");
    }

//    === login for Admin panel &
}
