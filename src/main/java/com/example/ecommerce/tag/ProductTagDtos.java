package com.example.ecommerce.tag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ProductTagDtos {

    private ProductTagDtos() {
    }

    public record CreateProductTagRequest(
            @NotBlank @Size(min = 1, max = 30) String tagText) {
    }

    public record UpdateProductTagRequest(
            @NotBlank @Size(min = 1, max = 30) String tagText) {
    }

    public record ProductTagResponse(
            Long id,
            Long productId,
            String tagText) {

        public static ProductTagResponse from(ProductTag tag) {
            return new ProductTagResponse(
                    tag.getId(),
                    tag.getProduct().getId(),
                    tag.getTagText());
        }
    }
}
