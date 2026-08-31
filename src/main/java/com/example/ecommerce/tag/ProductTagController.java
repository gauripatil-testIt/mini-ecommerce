package com.example.ecommerce.tag;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.tag.ProductTagDtos.CreateProductTagRequest;
import com.example.ecommerce.tag.ProductTagDtos.ProductTagResponse;
import com.example.ecommerce.tag.ProductTagDtos.UpdateProductTagRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products/{productId}/tags")
public class ProductTagController {

    private final ProductTagService service;

    public ProductTagController(ProductTagService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ProductTagResponse> create(
            @PathVariable Long productId, @Valid @RequestBody CreateProductTagRequest request) {
        ProductTagResponse created = service.create(productId, request);
        return ResponseEntity.created(URI.create("/api/products/" + productId + "/tags/" + created.id()))
                .body(created);
    }

    @GetMapping
    public List<ProductTagResponse> list(@PathVariable Long productId) {
        return service.list(productId);
    }

    @GetMapping("/{tagId}")
    public ProductTagResponse get(@PathVariable Long productId, @PathVariable Long tagId) {
        return service.get(productId, tagId);
    }

    @PutMapping("/{tagId}")
    public ProductTagResponse update(
            @PathVariable Long productId, @PathVariable Long tagId, @Valid @RequestBody UpdateProductTagRequest request) {
        return service.update(productId, tagId, request);
    }

    @PatchMapping("/{tagId}")
    public ProductTagResponse patch(
            @PathVariable Long productId, @PathVariable Long tagId, @Valid @RequestBody UpdateProductTagRequest request) {
        return service.update(productId, tagId, request);
    }

    @DeleteMapping("/{tagId}")
    public ResponseEntity<Void> delete(@PathVariable Long productId, @PathVariable Long tagId) {
        service.delete(productId, tagId);
        return ResponseEntity.noContent().build();
    }
}
