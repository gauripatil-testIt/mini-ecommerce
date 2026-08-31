package com.example.ecommerce.order;

import java.math.BigDecimal;
import java.util.List;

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
            // Backward-compatible response shape: expose the first line item.
            // (Order now supports multiple items, but existing API/tests expect single product/quantity.)
            OrderItem firstItem = order.getItems().isEmpty() ? null : order.getItems().get(0);
            Long productId = firstItem == null ? null : firstItem.getProduct().getId();
            Integer quantity = firstItem == null ? null : firstItem.getQuantity();
            BigDecimal unitPrice = firstItem == null ? null : firstItem.getProduct().getPrice();

            return new OrderResponse(
                    order.getId(),
                    order.getCustomer().getId(),
                    productId,
                    quantity,
                    unitPrice,
                    order.getStatus());
        }
    }

    public record OrderItemResponse(
            Long id,
            Long productId,
            Integer quantity,
            BigDecimal unitPrice) {

        public static OrderItemResponse from(OrderItem item) {
            return new OrderItemResponse(
                    item.getId(),
                    item.getProduct().getId(),
                    item.getQuantity(),
                    item.getProduct().getPrice());
        }
    }

    public record OrderItemsResponse(
            Long id,
            Long customerId,
            List<OrderItemResponse> items,
            OrderStatus status) {

        public static OrderItemsResponse from(Order order) {
            return new OrderItemsResponse(
                    order.getId(),
                    order.getCustomer().getId(),
                    order.getItems().stream().map(OrderItemResponse::from).toList(),
                    order.getStatus());
        }
    }
}
