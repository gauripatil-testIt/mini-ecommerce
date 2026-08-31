package com.example.ecommerce.tag;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.common.NotFoundException;
import com.example.ecommerce.product.Product;
import com.example.ecommerce.product.ProductService;
import com.example.ecommerce.tag.ProductTagDtos.CreateProductTagRequest;
import com.example.ecommerce.tag.ProductTagDtos.ProductTagResponse;
import com.example.ecommerce.tag.ProductTagDtos.UpdateProductTagRequest;

@Service
@Transactional
public class ProductTagService {

    private static final int MAX_TAGS_PER_PRODUCT = 20;

    private final ProductTagRepository repository;
    private final ProductService productService;

    public ProductTagService(ProductTagRepository repository, ProductService productService) {
        this.repository = repository;
        this.productService = productService;
    }

    public ProductTagResponse create(Long productId, CreateProductTagRequest request) {
        Product product = productService.findOrThrow(productId);

        String tagText = request.tagText().trim();

        if (repository.countByProductId(productId) >= MAX_TAGS_PER_PRODUCT) {
            throw new IllegalArgumentException("Product already has the maximum number of tags");
        }
        if (repository.existsByProductIdAndTagTextIgnoreCase(productId, tagText)) {
            throw new IllegalArgumentException("Tag already exists for this product: " + tagText);
        }

        ProductTag tag = new ProductTag(product, tagText);
        return ProductTagResponse.from(repository.save(tag));
    }

    @Transactional(readOnly = true)
    public ProductTagResponse get(Long productId, Long tagId) {
        return ProductTagResponse.from(findOrThrow(productId, tagId));
    }

    @Transactional(readOnly = true)
    public List<ProductTagResponse> list(Long productId) {
        productService.findOrThrow(productId);
        return repository.findByProductId(productId).stream().map(ProductTagResponse::from).toList();
    }

    public ProductTagResponse update(Long productId, Long tagId, UpdateProductTagRequest request) {
        ProductTag tag = findOrThrow(productId, tagId);
        String tagText = request.tagText().trim();

        if (!tag.getTagText().equalsIgnoreCase(tagText)
                && repository.existsByProductIdAndTagTextIgnoreCase(productId, tagText)) {
            throw new IllegalArgumentException("Tag already exists for this product: " + tagText);
        }

        tag.setTagText(tagText);
        return ProductTagResponse.from(repository.save(tag));
    }

    public void delete(Long productId, Long tagId) {
        repository.delete(findOrThrow(productId, tagId));
    }

    private ProductTag findOrThrow(Long productId, Long tagId) {
        productService.findOrThrow(productId);
        return repository.findByIdAndProductId(tagId, productId)
                .orElseThrow(() -> new NotFoundException("ProductTag", tagId));
    }
}
