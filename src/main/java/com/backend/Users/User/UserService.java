package com.backend.Users.User;

import com.backend.Common.DTOs.OtpResponse;
import com.backend.Common.Services.StoreAccessService;
import com.backend.Core.Security.JwtService;
import com.backend.Exception.Custom.User.InvalidOtpException;
import com.backend.Exception.Custom.User.SessionExpiredException;
import com.backend.Exception.Custom.User.UserNotFoundException;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Users.OTP.OtpSender;
import com.backend.Users.Role.RoleEntity;
import com.backend.Users.Role.RoleRepo;
import com.backend.Users.User.DTOs.*;
import com.backend.Users.User.DTOs.LoginDTOs.RequestHardLogin;
import com.backend.Users.User.DTOs.LoginDTOs.RequestPhoneLogin;
import com.backend.Users.User.DTOs.RegisterDTOs.RegisterRequest;
import com.backend.Users.User.DTOs.RegisterDTOs.RequestPhoneRegister;
import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
//@RequiredArgsConstructor
public class UserService {

    private static final String DEFAULT_ROLE = "CUSTOMER";

    private final UserRepo repo;
    private final StoreAccessService storeAccessService;
    private final StoreRepo storeRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RoleRepo roleRepo;
    private final OtpSender otpSender;


    public UserService(UserRepo repo, StoreAccessService storeAccessService, StoreRepo storeRepo, PasswordEncoder passwordEncoder1, JwtService jwtService, RoleRepo roleRepo, OtpSender otpSender) {
        this.repo = repo;
        this.storeAccessService = storeAccessService;
        this.storeRepo = storeRepo;
        this.passwordEncoder = passwordEncoder1;
        this.jwtService = jwtService;
        this.roleRepo = roleRepo;
        this.otpSender = otpSender;
    }


//    ========================= Login / Register With OTP =========================

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int OTP_VALID_SECONDS = 120;
    private static final int RESEND_WAIT_SECONDS = 30;
    private static final int MAX_ATTEMPTS = 5;
    private static final String BAD_OTP = "Invalid or expired OTP.";

    @Value("${app.otp.provider:log}")
    private String provider;

    // ---------- STEP 1: send OTP (login or register) ----------
    @Transactional
    public OtpSendResponse sendOtp(RequestPhoneLogin request) {
        StoreEntity store = storeAccessService.requireActive(TenantContext.getCurrentTenantId());
        String phone = request.phone().trim();

        // existing user = login, no user = register with only the phone
        UserEntity user = repo.findByPhoneAndStore_Id(phone, store.getId())
                .orElseGet(() -> createUser(phone, store));

        // block fast repeats (every SMS costs money)
        LocalDateTime now = LocalDateTime.now();
        if (user.getOtpSentAt() != null
                && user.getOtpSentAt().plusSeconds(RESEND_WAIT_SECONDS).isAfter(now)) {
            throw new IllegalArgumentException("Please wait a few seconds before asking for a new OTP.");
        }

        String otp = generateOtp();
        user.setOtpHash(passwordEncoder.encode(otp));
        user.setOtpExpiresAt(now.plusSeconds(OTP_VALID_SECONDS));
        user.setOtpSentAt(now);
        user.setOtpAttempts(0);
        repo.save(user);

        otpSender.send(phone, otp);   // if sending fails, everything here rolls back

        // the OTP goes back in the response ONLY in dev mode (provider = log)
        return new OtpSendResponse("OTP sent", "log".equals(provider) ? otp : null);
    }

    // ---------- STEP 2: verify OTP, then give the token ----------
    @Transactional(noRollbackFor = InvalidOtpException.class)   // so wrong attempts are saved
    public VerifyResult verifyOtp(RequestVerifyOtp request) {

        StoreEntity store = storeAccessService.requireActive(TenantContext.getCurrentTenantId());
        UserEntity user = repo.findByPhoneAndStore_Id(request.phone().trim(), store.getId())
                .orElseThrow(() -> new InvalidOtpException(BAD_OTP));

        boolean unusable = user.getOtpHash() == null
                || user.getOtpExpiresAt() == null
                || user.getOtpExpiresAt().isBefore(LocalDateTime.now())
                || user.getOtpAttempts() >= MAX_ATTEMPTS;
        if (unusable) {
            throw new InvalidOtpException(BAD_OTP);
        }

        if (!passwordEncoder.matches(request.otp(), user.getOtpHash())) {
            user.setOtpAttempts(user.getOtpAttempts() + 1);
            repo.save(user);
            throw new InvalidOtpException(BAD_OTP);
        }

        // correct: the OTP works only once
        user.setOtpHash(null);
        user.setOtpExpiresAt(null);
        user.setOtpAttempts(0);
        user.setVerified(true);
        repo.save(user);

        String token = jwtService.generateToken(user.getId(), user.getRole().getRole());
        return new VerifyResult(
                token,
                new LoginMeResponse(
                        true,
                        user.getName(),
                        user.getPhone(),
                        user.getEmail(),
                        user.getVerified()
                )
                );
    }

    private UserEntity createUser(String phone, StoreEntity store) {
        UserEntity user = new UserEntity();
        user.setPhone(phone);
        user.setStore(store);
        user.setRole(roleRepo.findByRole("CUSTOMER")          // use your real role lookup
                .orElseThrow(() -> new IllegalStateException("CUSTOMER role is missing")));
        return repo.save(user);
    }

    private String generateOtp() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }





//    ========================= Hard User Register =========================
    public UserResult registerUser(RegisterRequest request) {
        Long storeId = TenantContext.getCurrentTenantId();
        StoreEntity store = storeRepo
                .findById(storeId)
                .orElseThrow(() -> new RuntimeException("Store not found"));
        if (repo.existsByEmailAndStore_Id(
                request.email(),
                store.getId())) {
            throw new RuntimeException(
                    "User already has an account in this store"
            );
        }
        if (repo.existsByPhoneAndStore_Id(
                request.phone(),
                store.getId())) {
            throw new RuntimeException(
                    "User already has an account in this store"
            );
        }
        UserEntity newUser = new UserEntity();
        newUser.setName(request.name());
        newUser.setEmail(request.email());
        newUser.setPhone(request.phone());
        newUser.setPassword(passwordEncoder.encode(request.password()));
        newUser.setStore(store);
        RoleEntity role = roleRepo.findByRole(DEFAULT_ROLE).orElseThrow(()->new RuntimeException("Role Not found"));
        newUser.setRole(role);
        newUser.setVerified(false);
        repo.save(newUser);
        String token = jwtService.generateToken(
                newUser.getId(),
                newUser.getRole().getRole()
        );
        return new UserResult(
                token,
                "Registerd successfull"
        );
    }


//    ========================= Easy User Register =========================
    public UserResult registerPhone(@Valid RequestPhoneRegister request) {
        Long storeId = TenantContext.getCurrentTenantId();
        StoreEntity store = storeRepo
                .findById(storeId)
                .orElseThrow(() -> new RuntimeException("Store not found"));
        if (repo.existsByPhoneAndStore_Id(
                request.phone(),
                store.getId())) {
            throw new RuntimeException(
                    "User already has an account in this store"
            );
        }
        UserEntity newUser = new UserEntity();
        newUser.setName(request.name());
        newUser.setPhone(request.phone());
        newUser.setStore(store);
        RoleEntity role = roleRepo.findById(request.role()).orElseThrow(()->new RuntimeException("Role Not found"));
        newUser.setRole(role);
        newUser.setVerified(false);
        repo.save(newUser);
        String token = jwtService.generateToken(
                newUser.getId(),
                newUser.getRole().getRole()
        );
        return new UserResult(
                token,
                "Registerd successfull"
        );
}


//    ========================= Hard User Login =========================
    public UserResult loginUser(RequestHardLogin request) {

        Long tenantId = TenantContext.getCurrentTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);
        Optional<UserEntity> user;
        if (request.username().contains("@")) {
            user = repo.findByEmailAndStore_Id(
                    request.username(),
                    store.getId()
            );
        } else {
            user = repo.findByPhoneAndStore_Id(
                    request.username(),
                    store.getId()
            );
        }
        UserEntity existingUser = user.orElseThrow(() -> new RuntimeException("Invalid User"));
        if (!passwordEncoder.matches(
                request.password(),
                existingUser.getPassword()
        )) {
            throw new RuntimeException("Invalid Password");
        }
        String token = jwtService.generateToken(
                existingUser.getId(),
                existingUser.getRole().getRole()
        );
        return new UserResult(
                token,
                "Login successfull"
        );
    }



    @Transactional(readOnly = true)
    public LoginMeResponse currentUser(String token) {

        LoginMeResponse loggedOut = new LoginMeResponse(false, null, null, null, false);
        // 1. no cookie: an ordinary visitor
        if (token == null || token.isBlank()) return loggedOut;

        // 2. cookie exists: the token must be alive
        Long userId;
        String role;
        try {
            userId = jwtService.extractUserId(token);   // use your real JwtService method names.
            role = jwtService.extractRole(token);       // they must verify signature and expiry,
        } catch (JwtException | IllegalArgumentException e) {   // and throw when the token is bad or expired
            throw new SessionExpiredException();
        }

        // 3. a valid token of a seller or admin is not a customer session: do not log it out
        if (!"CUSTOMER".equals(role)) return loggedOut;

        // 4. the user must still exist in THIS store
        Optional<UserEntity> found =
                repo.findByIdAndStore_Id(userId, TenantContext.getCurrentTenantId());
        if (found.isEmpty()) throw new SessionExpiredException();   // deleted user, or a token from another store

        UserEntity u = found.get();
        return new LoginMeResponse(true, u.getName(), u.getPhone(), u.getEmail(),
                Boolean.TRUE.equals(u.getVerified()));
    }


}
