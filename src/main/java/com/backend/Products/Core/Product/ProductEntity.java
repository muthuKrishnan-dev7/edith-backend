package com.backend.Products.Core.Product;

import com.backend.Products.Catalog.Attributes.AttributeType.AttributeTypeEntity;
import com.backend.Products.Catalog.Categories.Category.CategoryEntity;
import com.backend.Products.Catalog.Categories.SubCategory.SubCategoryEntity;
import com.backend.Products.Catalog.Featured.FeaturedEntity;
import com.backend.Products.Catalog.Gender.GenderEntity;
import com.backend.Products.Catalog.Material.MaterialEntity;
import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "products",
        uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "slug"}),
        indexes = {
                @Index(columnList = "store_id")
})
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;

    private String name;  // name: "Men's Cotton Round Neck T-Shirt (Red)"
    @Column(columnDefinition = "TEXT")
    private String description;  // ====== Editable-📝 ======

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subcategory_id", nullable = true)
    private SubCategoryEntity subcategory;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_type_id", nullable = false)
    private AttributeTypeEntity attributeType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gender_id", nullable = false)
    private GenderEntity gender;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feature_id", nullable = true)
    private FeaturedEntity feature;  // ====== Editable-📝 ======
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)   // nullable — material irrelevant products-ku (e.g. electronics)
    private MaterialEntity material;   // "Cotton", "Polyester" — fixed, same for all variants

    private String slug;  // slug: "mens-cotton-round-neck-tshirt-red"

    private BigDecimal ratings;  // 4.5 / 4.7 ...
    private Long ratingCount;  // 2367 ratings ...

    private Boolean active;  // ====== Editable-📝 ======

    private LocalDateTime deletedAt = null;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

}
