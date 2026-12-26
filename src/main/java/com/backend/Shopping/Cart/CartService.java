package com.backend.Shopping.Cart;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Products.Core.ProductImages.ProductImageEntity;
import com.backend.Products.Core.ProductImages.ProductImageRepo;
import com.backend.Products.Core.ProductVariant.ProductVariantRepo;
import com.backend.Shopping.Cart.DTOs.AddToCartRequest;
import com.backend.Shopping.Cart.DTOs.CartItemResponse;
import com.backend.Shopping.Cart.DTOs.CartResponse;
import com.backend.Store.Store.StoreRepo;
import com.backend.Users.User.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepo cartRepo;
    private final ProductVariantRepo variantRepo;
    private final ProductImageRepo imageRepo;
    private final UserRepo userRepo;
    private final StoreRepo storeRepo;

    public void add(Long userId, AddToCartRequest req) {
        long storeId = TenantContext.requireTenantId();

        var variant = variantRepo.findById(req.variantId())
                .filter(v -> v.getProduct().getStore().getId().equals(storeId))
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Product not found"));

        var item = cartRepo.findByUserIdAndStoreIdAndVariantId(userId, storeId, req.variantId())
                .orElseGet(() -> {
                    var c = new CartEntity();
                    c.setUser(userRepo.getReferenceById(userId));
                    c.setStore(storeRepo.getReferenceById(storeId));
                    c.setVariant(variant);
                    c.setQuantity(0);
                    return c;
                });

        long quantity = (long) item.getQuantity() + req.quantity();
        checkStock(quantity, variant.getStockQuantity());
        item.setQuantity((int) quantity);
        cartRepo.save(item);
    }

    @Transactional(readOnly = true)
    public CartResponse get(Long userId) {
        var items = cartRepo
                .findByUserIdAndStoreIdOrderByIdDesc(userId, TenantContext.requireTenantId())
                .stream()
                .map(c -> {
                    var v = c.getVariant();
                    BigDecimal mrp = v.getPrice();
                    BigDecimal price = v.getDiscount_price() != null ? v.getDiscount_price() : mrp;
                    BigDecimal qty = BigDecimal.valueOf(c.getQuantity());

                    String imgUrl = imageRepo
                            .findFirstByProductVariant_IdAndDeletedAtIsNullOrderBySortOrderAsc(v.getId())
                            .map(ProductImageEntity::getImageUrl)
                            .orElse(null);

                    return new CartItemResponse(c.getId(), v.getId(), v.getProduct().getId(),
                            v.getProduct().getName(), v.getAttributeValue().getLabel(),
                            v.getColor().getName(), imgUrl, mrp, price,
                            c.getQuantity(), v.getStockQuantity(),
                            mrp.multiply(qty), price.multiply(qty));
                })
                .toList();

        BigDecimal mrpTotal = items.stream().map(CartItemResponse::mrpLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal subtotal = items.stream().map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(items, mrpTotal, mrpTotal.subtract(subtotal), subtotal);
    }

    public void update(Long userId, Long id, int quantity) {
        if (quantity < 1) throw error(HttpStatus.BAD_REQUEST, "Minimum quantity is 1");
        var item = find(userId, id);
        checkStock(quantity, item.getVariant().getStockQuantity());
        item.setQuantity(quantity);
    }

    public void remove(Long userId, Long id) {
        cartRepo.delete(find(userId, id));
    }

    private CartEntity find(Long userId, Long id) {
        return cartRepo.findByIdAndUserIdAndStoreId(id, userId, TenantContext.requireTenantId())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Cart item not found"));
    }

    private void checkStock(long quantity, int stock) {
        if (quantity > stock)
            throw error(HttpStatus.CONFLICT, stock == 0 ? "Out of stock" : "Only " + stock + " left");
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }


}
