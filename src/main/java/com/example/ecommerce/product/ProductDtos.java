package com.example.ecommerce.product;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class ProductDtos {

    private ProductDtos() {
    }

    public record CreateProductRequest(
            @NotBlank String name,
            @NotBlank String sku,
            @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal price,
            @NotNull @Min(0) Integer stock,
            @NotNull ProductStatus status) {
    }

    public record UpdateProductRequest(
            @NotBlank String name,
            @NotBlank String sku,
            @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal price,
            @NotNull @Min(0) Integer stock,
            @NotNull ProductStatus status) {
    }

    public record ProductResponse(
            Long id,
            String name,
            String sku,
            BigDecimal price,
            Integer stock,
            ProductStatus status) {

        public static ProductResponse from(Product product) {
            return new ProductResponse(
                    product.getId(),
                    product.getName(),
                    product.getSku(),
                    product.getPrice(),
                    product.getStock(),
                    product.getStatus());
        }
    }
}
