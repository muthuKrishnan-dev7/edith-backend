package com.backend.StoreCreation.StoreType;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "store_type")
public class StoreTypeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String storeType;   // FASHION, ELECTRONICS, BOUTIQUE, ---

}
