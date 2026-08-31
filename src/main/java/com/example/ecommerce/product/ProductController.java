package com.example.ecommerce.product;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.product.ProductDtos.CreateProductRequest;
import com.example.ecommerce.product.ProductDtos.ProductResponse;
import com.example.ecommerce.product.ProductDtos.UpdateProductRequest;
import com.example.ecommerce.review.ProductReviewDtos.ProductReviewResponse;
import com.example.ecommerce.review.ProductReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;
    private final ProductReviewService reviewService;

    public ProductController(ProductService service, ProductReviewService reviewService) {
        this.service = service;
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/products/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<ProductResponse> list() {
        return service.list();
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}/reviews")
    public Page<ProductReviewResponse> reviews(@PathVariable Long productId, Pageable pageable) {
        return reviewService.listByProduct(productId, pageable);
    }
}
