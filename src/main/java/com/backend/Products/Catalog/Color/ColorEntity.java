package com.backend.Products.Catalog.Color;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "color")
public class ColorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;
    @Column(nullable = false, unique = true, length = 50)
    private String name;        // "Black", "Navy Blue"
    @Column(length = 7)
    private String hexCode;     // "#000000"

}