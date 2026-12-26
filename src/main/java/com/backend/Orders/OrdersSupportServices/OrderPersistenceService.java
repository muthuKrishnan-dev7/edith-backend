package com.backend.Orders.OrdersSupportServices;

import com.backend.Orders.DTOs.RequestOrder.OrderCreationRequest;
import com.backend.Orders.DTOs.RequestOrder.RequestAddress;
import com.backend.Orders.OrderItems.OrderItemsEntity;
import com.backend.Orders.OrderItems.OrderItemsRepo;
import com.backend.Orders.Orders.OrdersEntity;
import com.backend.Orders.Orders.OrdersRepo;
import com.backend.Payments.PaymentEntity;
import com.backend.Payments.PaymentRepo;
import com.backend.Products.Core.Product.ProductEntity;
import com.backend.Products.Core.ProductImages.ProductImageRepo;
import com.backend.Products.Core.ProductVariant.ProductVariantEntity;
import com.backend.Products.Core.ProductVariant.ProductVariantRepo;
import com.backend.Shopping.Address.AddressLabel;
import com.backend.Shopping.Address.UserAddressEntity;
import com.backend.Shopping.Address.UserAddressRepo;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import com.backend.Store.StoreCommerce.StoreCommerceEntity;
import com.backend.Store.StoreCommerce.StoreCommerceRepo;
import com.backend.Users.User.UserEntity;
import com.backend.Users.User.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderPersistenceService {

    private static final int MAX_QTY_PER_ITEM = 10;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final OrdersRepo ordersRepository;
    private final OrderItemsRepo orderItemsRepository;
    private final ProductVariantRepo variantRepository;
    private final ProductImageRepo productImageRepo;
    private final StoreCommerceRepo storeCommerceRepo;
    private final UserAddressRepo addressRepository;
    private final StoreRepo storeRepository;
    private final UserRepo userRepository;
    private final PaymentRepo paymentRepo;

    @Transactional
    public OrdersEntity createPendingOrder(Long storeId, Long userId, String key, String hash,
                                           OrderCreationRequest req) {

        StoreEntity store = storeRepository.getReferenceById(storeId);
        UserEntity user = userRepository.getReferenceById(userId);

        StoreCommerceEntity commerce = storeCommerceRepo.findByStoreId(storeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT, "Store settings are not configured."));

        BigDecimal taxRate = Boolean.TRUE.equals(commerce.getTaxEnabled())
                && commerce.getTaxPercentage() != null
                ? commerce.getTaxPercentage()
                : BigDecimal.ZERO;

        OrdersEntity order = new OrdersEntity();
        order.setStore(store);
        order.setUser(user);
        order.setIdempotencyKey(key);
        order.setRequestHash(hash);
        order.setOrderNumber(generateOrderNumber());
        applyShippingAddress(order, req, userId);

        // 1) cart la same variant rendu thadavai vandha merge pannunga (qty limit bypass aagaama)
        Map<Long, OrderCreationRequest.Item> merged = new LinkedHashMap<>();
        for (OrderCreationRequest.Item it : req.items()) {
            merged.merge(it.variantId(), it, (a, b) -> {
                if (!a.productId().equals(b.productId())) badRequest("Invalid items.");
                return new OrderCreationRequest.Item(a.productId(), a.variantId(), a.qty() + b.qty());
            });
        }

        BigDecimal subTotal = BigDecimal.ZERO, discountTotal = BigDecimal.ZERO,
                taxable = BigDecimal.ZERO, tax = BigDecimal.ZERO;
        List<OrderItemsEntity> lines = new ArrayList<>();

        for (OrderCreationRequest.Item it : merged.values()) {
            if (it.qty() > MAX_QTY_PER_ITEM) badRequest("Maximum " + MAX_QTY_PER_ITEM + " per item.");

            // 2) variant ee intha store, intha product, active ah irukkanum
            ProductVariantEntity v = variantRepository
                    .findActiveByIdAndProductIdAndStoreId(it.variantId(), it.productId(), storeId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "An item in your cart is no longer available."));
            ProductEntity p = v.getProduct();

            // 3) atomic stock reduce: UPDATE ... SET stock = stock - :q WHERE id = :id AND stock >= :q
            if (variantRepository.decrementStock(v.getId(), it.qty()) == 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Not enough stock for " + p.getName() + ".");
            }

            // 4) price ellam DB la irundhu mattum
            BigDecimal qty = BigDecimal.valueOf(it.qty());
            BigDecimal unitPrice = v.getPrice();                          // adjust: MRP
            BigDecimal sellingPrice = v.getDiscount_price() != null            // adjust: discounted price
                    ? v.getDiscount_price()
                    : unitPrice;

// safety: discounted price MRP vida athigama irukka koodathu, negative um aaga koodathu
            if (sellingPrice.signum() < 0 || sellingPrice.compareTo(unitPrice) > 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Price for " + p.getName() + " is invalid. Please contact the store.");
            }

            BigDecimal discountPerUnit = unitPrice.subtract(sellingPrice);      // 500 - 475 = 25
            BigDecimal lineTaxable = sellingPrice.multiply(qty);                // 475 * 2 = 950

            BigDecimal lineTax = lineTaxable.multiply(taxRate)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);  // 950 * 18% = 171

            subTotal = subTotal.add(unitPrice.multiply(qty));
            discountTotal = discountTotal.add(discountPerUnit.multiply(qty));
            taxable = taxable.add(lineTaxable);
            tax = tax.add(lineTax);

            OrderItemsEntity line = new OrderItemsEntity();
            line.setStore(store);
            line.setOrder(order);
            line.setProduct(p);
            line.setProductVariant(v);

            productImageRepo
                    .findFirstByProductVariant_IdAndDeletedAtIsNullOrderBySortOrderAsc(v.getId())
                    .ifPresent(image -> {
                        line.setImageUrl(image.getImageUrl());
                        line.setPublicId(image.getPublicId());
                    });

            line.setProductName(p.getName());
            line.setProductColor(v.getColor() != null ? v.getColor().getName() : null);
            line.setProductSize(v.getAttributeValue() != null ? v.getAttributeValue().getLabel() : null);
            line.setSku(v.getSku());
            line.setUnitPrice(unitPrice);
            line.setDiscountAmount(discountPerUnit);
            line.setQuantity(it.qty());
            line.setTaxableAmount(lineTaxable);
            line.setTaxRate(taxRate);
            line.setTaxAmount(lineTax);
            line.setLineTotal(lineTaxable.add(lineTax));
            lines.add(line);
        }

        BigDecimal shipping = calculateShipping(store, taxable);
        BigDecimal platformFee = calculatePlatformFee(store, taxable);

        order.setSubTotal(subTotal);
        order.setDiscountTotal(discountTotal);
        order.setTaxableAmount(taxable);
        order.setTaxAmount(tax);
        order.setShippingAmount(shipping);
        order.setPlatformFee(platformFee);
        order.setGrandTotal(taxable.add(tax).add(shipping).add(platformFee));

        // flush: unique violation inga, transaction kulla immediate ah varum
        ordersRepository.saveAndFlush(order);
        orderItemsRepository.saveAll(lines);
        return order;
    }

    private void applyShippingAddress(OrdersEntity order, OrderCreationRequest req, Long userId) {
        boolean hasId = req.addressId() != null, hasNew = req.address() != null;
        if (hasId == hasNew) badRequest("Provide either a saved address or a new address.");

        if (hasId) {
            // vera user oda address use panna koodathu
            UserAddressEntity a = addressRepository.findByIdAndUserId(req.addressId(), userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid address."));
            try {
                order.setAddressLabel(AddressLabel.valueOf(a.getLabel().toString()));
            } catch (IllegalArgumentException | NullPointerException e) {
                badRequest("Invalid address label.");
            }
            order.setRecipientName(a.getName());
            order.setPhone(a.getPhone());
            order.setAlternatePhone(a.getAlternatePhone());
            order.setEmail(a.getEmail());
            order.setAddressLine1(a.getAddressLine1());
            order.setAddressLine2(a.getAddressLine2());
            order.setCity(a.getCity());
            order.setDistrict(a.getDistrict());
            order.setState(a.getState());
            order.setPincode(a.getPincode());
            order.setCountry(a.getCountry());
        } else {
            RequestAddress a = req.address();
            try {
                order.setAddressLabel(AddressLabel.valueOf(a.label()));
            } catch (IllegalArgumentException | NullPointerException e) {
                badRequest("Invalid address label.");
            }
            order.setRecipientName(a.recipientName());
            order.setPhone(a.phone());
            order.setAlternatePhone(a.alternatePhone());
            order.setEmail(a.email());
            order.setAddressLine1(a.addressLine1());
            order.setAddressLine2(a.addressLine2());
            order.setCity(a.city());
            order.setDistrict(a.district());
            order.setState(a.state());
            order.setPincode(a.pincode());
            order.setCountry(a.country());
        }
    }

    @Transactional
    public void attachRazorpayOrder(Long orderId, String rzpOrderId) {
        if (ordersRepository.setRazorpayOrderIdIfAbsent(orderId, rzpOrderId) == 0) return; // vera request munnadi set pannitaanga

        OrdersEntity order = ordersRepository.findById(orderId).orElseThrow();
        PaymentEntity p = new PaymentEntity();
        p.setStore(order.getStore());
        p.setOrder(order);
        p.setRazorpayOrderId(rzpOrderId);
        p.setAmount(order.getGrandTotal());
        p.setCurrency(order.getCurrency());
        paymentRepo.save(p);
    }

    private String generateOrderNumber() {
        StringBuilder sb = new StringBuilder("ORD-");
        for (int i = 0; i < 8; i++) sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        return sb.toString();
    }

    private BigDecimal calculateShipping(StoreEntity store, BigDecimal taxable) { return BigDecimal.ZERO; }   // your rule
    private BigDecimal calculatePlatformFee(StoreEntity store, BigDecimal taxable) { return BigDecimal.ZERO; } // your rule

    private static void badRequest(String msg) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }
}
