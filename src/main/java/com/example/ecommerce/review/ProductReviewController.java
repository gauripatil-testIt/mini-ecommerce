package com.example.ecommerce.review;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.review.ProductReviewDtos.CreateProductReviewRequest;
import com.example.ecommerce.review.ProductReviewDtos.ProductReviewResponse;
import com.example.ecommerce.review.ProductReviewDtos.UpdateProductReviewRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/product-reviews")
public class ProductReviewController {

    private final ProductReviewService service;

    public ProductReviewController(ProductReviewService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ProductReviewResponse> create(@Valid @RequestBody CreateProductReviewRequest request) {
        ProductReviewResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/product-reviews/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public ProductReviewResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public ProductReviewResponse update(@PathVariable Long id, @Valid @RequestBody UpdateProductReviewRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @RequestParam Long customerId) {
        service.delete(id, customerId);
        return ResponseEntity.noContent().build();
    }
}
