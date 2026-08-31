package com.example.ecommerce.order;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public final class OrderDtos {

    private OrderDtos() {
    }

    public record CreateOrderRequest(
            @NotNull Long customerId,
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity,
            @NotNull OrderStatus status) {
    }

    public record UpdateOrderRequest(
            @NotNull Long customerId,
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity,
            @NotNull OrderStatus status) {
    }

    public record OrderResponse(
            Long id,
            Long customerId,
            Long productId,
            Integer quantity,
            BigDecimal unitPrice,
            OrderStatus status) {

        public static OrderResponse from(Order order) {
            return new OrderResponse(
                    order.getId(),
                    order.getCustomer().getId(),
                    order.getProduct().getId(),
                    order.getQuantity(),
                    order.getUnitPrice(),
                    order.getStatus());
        }
    }
}
