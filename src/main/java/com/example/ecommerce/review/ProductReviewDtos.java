package com.example.ecommerce.review;

import java.time.Instant;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class ProductReviewDtos {

    private ProductReviewDtos() {
    }

    public record CreateProductReviewRequest(
            @NotNull Long customerId,
            @NotNull Long orderId,
            @NotNull Long productId,
            @NotNull @Min(1) @Max(5) Integer rating,
            @Size(max = 1000) String comment) {
    }

    public record UpdateProductReviewRequest(
            @NotNull Long customerId,
            @NotNull @Min(1) @Max(5) Integer rating,
            @Size(max = 1000) String comment) {
    }

    public record ProductReviewResponse(
            Long id,
            Long orderId,
            Long productId,
            Long customerId,
            Integer rating,
            String comment,
            Instant createdAt,
            Instant updatedAt) {

        public static ProductReviewResponse from(ProductReview review) {
            return new ProductReviewResponse(
                    review.getId(),
                    review.getOrder().getId(),
                    review.getProduct().getId(),
                    review.getOrder().getCustomer().getId(),
                    review.getRating(),
                    review.getComment(),
                    review.getCreatedAt(),
                    review.getUpdatedAt());
        }
    }
}
