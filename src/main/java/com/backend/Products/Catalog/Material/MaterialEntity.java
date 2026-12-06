package com.backend.Products.Catalog.Material;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "material")
public class MaterialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;

    @Column(nullable = false, unique = true, length = 50)
    private String materialName;   // "Cotton", "Polyester", "Silk"
    private Boolean active=true;

}