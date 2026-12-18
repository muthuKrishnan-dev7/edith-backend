package com.backend.Users.User;

import com.backend.Store.Store.StoreEntity;
import com.backend.Users.Role.RoleEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "users",   // keep your real table name
        uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "phone"}))
public class UserEntity {
    @Id
    @GeneratedValue(strategy =GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phone;
    private String password;

    private Boolean verified;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)  // For testing, In Live change this into false
    private StoreEntity store;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private RoleEntity role;

    // ---------- OTP ----------
    private String otpHash;               // was "otp": rename it, and never store the plain OTP
    private LocalDateTime otpExpiresAt;   // keep as it is
    private LocalDateTime otpSentAt;      // new: for the 30-second resend wait
    private Integer otpAttempts = 0;      // new: counts wrong tries

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime UpdatedAt;

}
