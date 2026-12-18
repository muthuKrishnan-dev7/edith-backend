package com.backend.Products.Core.Product.Service;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Products.Core.Product.DTOs.previewCheckout.PreviewCheckoutRequest;
import com.backend.Products.Core.Product.DTOs.previewCheckout.PreviewCheckoutResponse;
import com.backend.Products.Core.Product.ProductEntity;
import com.backend.Products.Core.ProductImages.ProductImageEntity;
import com.backend.Products.Core.ProductImages.ProductImageRepo;
import com.backend.Products.Core.ProductVariant.ProductVariantEntity;
import com.backend.Products.Core.ProductVariant.ProductVariantRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private static final int MAX_QTY = 10;

    private final ProductVariantRepo variantRepo;
    private final ProductImageRepo imageRepo;

    @Transactional(readOnly = true)
    public PreviewCheckoutResponse preview(PreviewCheckoutRequest request) {

        Long storeId = TenantContext.requireTenantId();

        // 1. The same variant sent twice becomes one line (quantities added)
        Map<Long, PreviewCheckoutRequest.Item> lines = new LinkedHashMap<>();
        for (PreviewCheckoutRequest.Item item : request.items()) {
            lines.merge(item.variantId(), item, (a, b) ->
                    new PreviewCheckoutRequest.Item(a.productId(), a.variantId(), a.qty() + b.qty()));
        }

        // 2. Load variants and their first images, 2 queries in total
        List<Long> variantIds = new ArrayList<>(lines.keySet());

        Map<Long, ProductVariantEntity> variants = variantRepo
                .findForCheckout(variantIds, storeId).stream()
                .collect(Collectors.toMap(ProductVariantEntity::getId, v -> v));

        Map<Long, String> images = imageRepo.findFirstImages(variantIds).stream()
                .collect(Collectors.toMap(
                        i -> i.getProductVariant().getId(),
                        ProductImageEntity::getImageUrl,
                        (first, second) -> first));

        // 3. Build every line
        List<PreviewCheckoutResponse.Item> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal mrpTotal = BigDecimal.ZERO;

        for (PreviewCheckoutRequest.Item line : lines.values()) {
            ProductVariantEntity v = variants.get(line.variantId());

            // not found, or from another store, or the product id does not match the variant
            if (v == null || !v.getProduct().getId().equals(line.productId())) {
                throw new IllegalArgumentException(
                        "Some items are not available anymore. Please refresh your cart.");
            }

            ProductEntity p = v.getProduct();
            int qty = line.qty();
            int stock = v.getStockQuantity() == null ? 0 : v.getStockQuantity();

            // price: the offer price only when it is above 0 and below the price
            BigDecimal mrp = money(v.getPrice());
            BigDecimal offer = v.getDiscount_price();
            boolean hasOffer = offer != null && offer.signum() > 0
                    && offer.compareTo(v.getPrice()) < 0;
            BigDecimal unitPrice = hasOffer ? money(offer) : mrp;

            // can this line be bought?
            String message = null;
            if (p.getDeletedAt() != null || v.getDeletedAt() != null
                    || !Boolean.TRUE.equals(p.getActive())
                    || !Boolean.TRUE.equals(v.getActive())) {
                message = "This item is not available.";
            } else if (stock <= 0) {
                message = "Out of stock.";
            } else if (qty > stock) {
                message = "Only " + stock + " left.";
            } else if (qty > MAX_QTY) {
                message = "Maximum " + MAX_QTY + " per item.";
            }
            boolean available = message == null;

            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
            if (available) {
                subtotal = subtotal.add(lineTotal);                              // only buyable lines go into the bill
                mrpTotal = mrpTotal.add(mrp.multiply(BigDecimal.valueOf(qty)));
            }

            items.add(new PreviewCheckoutResponse.Item(
                    p.getId(),
                    v.getId(),
                    p.getName(),
                    v.getAttributeValue().getLabel(),
                    v.getColor() == null ? null : v.getColor().getName(),
                    images.get(v.getId()),             // null if the variant has no image
                    unitPrice,
                    mrp,
                    qty,
                    stock,
                    lineTotal,
                    available,
                    message));
        }

        // 4. Summary
        BigDecimal savings = mrpTotal.subtract(subtotal);       // 0 when no item has an offer
        BigDecimal savingsPercent = mrpTotal.signum() > 0
                ? savings.multiply(BigDecimal.valueOf(100)).divide(mrpTotal, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;                              // empty bill: avoid dividing by zero

        BigDecimal discount = BigDecimal.ZERO;                  // coupons come later
        BigDecimal shipping = calculateShipping(subtotal);
        BigDecimal tax = BigDecimal.ZERO;                       // prices include tax
        BigDecimal total = subtotal.subtract(discount).add(shipping).add(tax);

        return new PreviewCheckoutResponse(
                items,
                new PreviewCheckoutResponse.Summary(
                        money(mrpTotal), money(savings), money(savingsPercent),
                        money(subtotal), money(discount), money(shipping), money(tax), money(total)));
    }

    // Later: read the shipping charge and the free-shipping limit from the store settings
    private BigDecimal calculateShipping(BigDecimal subtotal) {
        return BigDecimal.ZERO;
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}