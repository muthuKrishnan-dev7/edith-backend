package com.backend.Shopping.Cart;

import com.backend.Shopping.Cart.DTOs.AddToCartRequest;
import com.backend.Shopping.Cart.DTOs.CartItemResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/cart")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public List<CartItemResponse> get(@AuthenticationPrincipal Long userId) {
        return cartService.get(userId).items();
    }

    @PostMapping
    public void add(@AuthenticationPrincipal Long userId, @Valid @RequestBody AddToCartRequest req) {
        cartService.add(userId, req);
    }

    @PatchMapping("/{id}")
    public void update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                       @RequestParam int quantity) {
        cartService.update(userId, id, quantity);
    }

    @DeleteMapping("/{id}")
    public void remove(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        cartService.remove(userId, id);
    }

}
