package com.backend.Users.Role;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "role")
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String role;

}

// ADMIN(Me), STORE_OWNER(Seller), STORE_STAFF(Staff), CUSTOMER(Users)