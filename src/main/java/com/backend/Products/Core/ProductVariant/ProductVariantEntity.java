package com.backend.Products.Core.ProductVariant;

import com.backend.Products.Catalog.Attributes.AttributeValues.AttributeValuesEntity;
import com.backend.Products.Catalog.Color.ColorEntity;
import com.backend.Products.Core.Product.ProductEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "product_variants")
public class ProductVariantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_value_id", nullable = false)
    private AttributeValuesEntity attributeValue;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "color_id", nullable = false)
    private ColorEntity color;

    @NotNull
    @Min(0)
    private Integer stockQuantity;  // ====== Edited-📝 ======
    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal price;  // ====== Edited-📝 ======
    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal discount_price;  // ====== Edited-📝 ======

    @Column(unique = true)
    private String sku;   // Stock_Keeping_Unit => "ST001-TSH-M-BLK-917" subCate-cloth-size-color

    private Boolean active=true;  // ====== Edited-📝 ======

    private LocalDateTime deletedAt=null;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
