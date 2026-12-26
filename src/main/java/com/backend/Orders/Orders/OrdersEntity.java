package com.backend.Orders.Orders;

import com.backend.Orders.Enums.OrderStatus;
import com.backend.Orders.Enums.PaymentMethod;
import com.backend.Orders.Enums.PaymentStatus;
import com.backend.Orders.Enums.WhatsappStatus;
import com.backend.Store.Store.StoreEntity;
import com.backend.Shopping.Address.AddressLabel;
import com.backend.Users.User.UserEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_orders_store_order_number",
                        columnNames = {"store_id", "order_number"}),
                @UniqueConstraint(name = "uk_orders_store_idempotency_key",
                        columnNames = {"store_id", "idempotency_key"})
        },
        indexes = {
                @Index(name = "idx_orders_store_created_at",
                        columnList = "store_id, created_at")
        })
@Getter @Setter
@NoArgsConstructor
public class OrdersEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, length = 64)
    private String idempotencyKey;
    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;
    @Column(name = "razorpay_order_id")
    private String razorpayOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "order_number", nullable = false, updatable = false)
    private String orderNumber; // auto generated

    // ---------------- Status ----------------
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus orderStatus = OrderStatus.PENDING;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod = PaymentMethod.NONE;

    @Enumerated(EnumType.STRING)
    private WhatsappStatus whatsappStatus = WhatsappStatus.NOT_SENT;

    // ---------------- Amounts ----------------
    // LineTotal = subTotal - discountAmount + taxAmount + shippingAmount + platformFee
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subTotal = BigDecimal.ZERO;          // Sum of (unitPrice * quantity) of all products
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountTotal = BigDecimal.ZERO;     // Sum of (discount per unit * quantity) of all products
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxableAmount = BigDecimal.ZERO;     // subTotal - discountTotal
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;        // taxableAmount * tax%
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal shippingAmount = BigDecimal.ZERO;    // shipping charges
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal platformFee = BigDecimal.ZERO;       // charged to customer, not part of client's base amount
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal grandTotal = BigDecimal.ZERO;        // taxableAmount + taxAmount + shippingAmount + platformFee

    @Column(nullable = false, length = 3)
    private String currency = "INR";
    private String couponCode;

    // ---------------- Shipping ----------------
    @Enumerated(EnumType.STRING)
    @Column(name = "address_label")
    private AddressLabel addressLabel;
    private String recipientName;
    private String phone;
    private String alternatePhone;
    private String email;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String district;
    private String state;
    @Pattern(regexp = "\\d{6}", message = "Invalid pincode")
    private String pincode;
    private String country;


    private String customerNote;
    private String trackingNumber;
    private String courierName;

    // ---------------- Timestamps ----------------

    @Column(name = "estimated_delivery_date")
    private LocalDate estimatedDeliveryDate;

    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}