package com.backend.Orders.DTOs.RequestOrder;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderCreationRequest(

        @NotEmpty(message = "Select at least one item.")
        @Size(max = 20, message = "Too many items.")
        List<@Valid Item> items,
        Long addressId,
        RequestAddress address
)

{
    public record Item(
            @NotNull(message = "Product id is required.")
            Long productId,

            @NotNull(message = "Variant id is required.")
            Long variantId,

            @NotNull(message = "Quantity is required.")
            @Min(value = 1, message = "Quantity must be at least 1.")
            @Max(value = 10, message = "Maximum 10 per item.")   // change to your own limit
            Integer qty
    ) {}
}