package com.backend.Products.Catalog.Color;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "color",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_color_store_name",
                columnNames = {"store_id", "name"}))
public class ColorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;

    @Column(nullable = false, length = 50)
    private String name;          // "Black", "Navy Blue"

    @Column(name = "hex_code", length = 7)
    private String hexCode;       // "#000000"

    @Column(nullable = false)
    private boolean active = true;
}