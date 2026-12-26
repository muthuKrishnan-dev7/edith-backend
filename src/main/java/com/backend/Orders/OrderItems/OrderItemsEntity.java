package com.backend.Orders.OrderItems;

import com.backend.Orders.Orders.OrdersEntity;
import com.backend.Products.Core.Product.ProductEntity;
import com.backend.Products.Core.ProductVariant.ProductVariantEntity;
import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_items",
        indexes = {
                @Index(columnList = "order_id"),  // I have doubt on it, is it really need ?
                @Index(columnList = "store_id")
        })
@Getter
@Setter
@NoArgsConstructor
public class OrderItemsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store; // always copy from order.getStore()
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrdersEntity order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = true)
    private ProductEntity product;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id", nullable = true)
    private ProductVariantEntity productVariant;

    // ---------------- Snapshot at order time (later product edits must not change old orders) ----------------
    @Column(nullable = false)
    private String productName;
    private String productColor;
    private String productSize;
    private String imageUrl;
    private String publicId;
    private String sku;

    // ---------------- Amounts ----------------
    // lineTotal = (unitPrice * quantity) - (discountAmount * qty)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;                           // Original selling price per unit  (500rs)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;    // Discount amount per unit (500*5% = 25)

    @Column(nullable = false)
    private Integer quantity;                               // qty  (2)

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxableAmount;                       // (unitPrice - discountAmount) * quantity ((500-25) * 2 = 950)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxRate;                             // tax rate  (18%)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;         // taxable amount * tax rate (950 * 18% = 171)

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;                           // taxableAmount + taxAmount  (950 + 171 = 1121)

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}