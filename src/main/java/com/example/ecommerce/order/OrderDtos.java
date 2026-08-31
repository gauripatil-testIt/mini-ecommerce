package com.example.ecommerce.order;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class OrderDtos {

    private OrderDtos() {
    }

    public record CreateOrderRequest(
            @NotBlank String customerName,
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity,
            @NotNull OrderStatus status) {
    }

    public record UpdateOrderRequest(
            @NotBlank String customerName,
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity,
            @NotNull OrderStatus status) {
    }

    public record OrderResponse(
            Long id,
            String customerName,
            Long productId,
            Integer quantity,
            BigDecimal unitPrice,
            OrderStatus status) {

        public static OrderResponse from(Order order) {
            return new OrderResponse(
                    order.getId(),
                    order.getCustomerName(),
                    order.getProduct().getId(),
                    order.getQuantity(),
                    order.getUnitPrice(),
                    order.getStatus());
        }
    }
}
