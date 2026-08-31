package com.example.ecommerce.cart;

import jakarta.validation.constraints.NotNull;

public final class CartDtos {

    private CartDtos() {
    }

    public record CreateCartRequest(
            @NotNull Long customerId) {
    }

    public record CartResponse(
            Long id,
            Long customerId) {

        public static CartResponse from(Cart cart) {
            return new CartResponse(
                    cart.getId(),
                    cart.getCustomer().getId());
        }
    }
}
