package com.example.ecommerce.cart;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public final class CartItemDtos {

    private CartItemDtos() {
    }

    public record CreateCartItemRequest(
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity) {
    }

    public record UpdateCartItemRequest(
            @NotNull @Min(1) Integer quantity) {
    }

    public record CartItemResponse(
            Long id,
            Long cartId,
            Long productId,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {

        public static CartItemResponse from(CartItem item) {
            BigDecimal unitPrice = item.getProduct().getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
            return new CartItemResponse(
                    item.getId(),
                    item.getCart().getId(),
                    item.getProduct().getId(),
                    item.getQuantity(),
                    unitPrice,
                    lineTotal);
        }
    }
}
