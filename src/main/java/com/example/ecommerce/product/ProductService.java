package com.example.ecommerce.product;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.common.NotFoundException;
import com.example.ecommerce.product.ProductDtos.CreateProductRequest;
import com.example.ecommerce.product.ProductDtos.ProductResponse;
import com.example.ecommerce.product.ProductDtos.UpdateProductRequest;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductResponse create(CreateProductRequest request) {
        if (repository.existsBySku(request.sku())) {
            throw new IllegalArgumentException("SKU already exists: " + request.sku());
        }
        Product product = new Product(
                request.name(), request.sku(), request.price(), request.stock(), request.status());
        return ProductResponse.from(repository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return ProductResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list() {
        return repository.findAll().stream().map(ProductResponse::from).toList();
    }

    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = findOrThrow(id);
        if (!product.getSku().equals(request.sku()) && repository.existsBySku(request.sku())) {
            throw new IllegalArgumentException("SKU already exists: " + request.sku());
        }
        product.setName(request.name());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setStatus(request.status());
        return ProductResponse.from(repository.save(product));
    }

    public void delete(Long id) {
        repository.delete(findOrThrow(id));
    }

    public Product findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Product", id));
    }
}
