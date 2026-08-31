package com.example.ecommerce.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.common.NotFoundException;
import com.example.ecommerce.order.Order;
import com.example.ecommerce.order.OrderItem;
import com.example.ecommerce.order.OrderItemRepository;
import com.example.ecommerce.order.OrderRepository;
import com.example.ecommerce.product.Product;
import com.example.ecommerce.product.ProductService;
import com.example.ecommerce.review.ProductReviewDtos.CreateProductReviewRequest;
import com.example.ecommerce.review.ProductReviewDtos.ProductReviewResponse;
import com.example.ecommerce.review.ProductReviewDtos.UpdateProductReviewRequest;

@Service
@Transactional
public class ProductReviewService {

    private final ProductReviewRepository repository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductService productService;

    public ProductReviewService(
            ProductReviewRepository repository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductService productService) {
        this.repository = repository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productService = productService;
    }

    public ProductReviewResponse create(CreateProductReviewRequest request) {
        Order order = findOrderOrThrow(request.orderId());
        Product product = productService.findOrThrow(request.productId());

        if (!order.getCustomer().getId().equals(request.customerId())) {
            throw new IllegalArgumentException("Customer is not the owner of this order");
        }

        boolean productInOrder = orderItemRepository.findByOrderId(order.getId()).stream()
                .map(OrderItem::getProduct)
                .anyMatch(orderedProduct -> orderedProduct.getId().equals(product.getId()));
        if (!productInOrder) {
            throw new IllegalArgumentException("Product was not purchased in this order");
        }

        if (repository.existsByOrderIdAndProductId(order.getId(), product.getId())) {
            throw new IllegalArgumentException("Product already reviewed for this order");
        }

        ProductReview review = new ProductReview(order, product, request.rating(), request.comment());
        return ProductReviewResponse.from(repository.save(review));
    }

    @Transactional(readOnly = true)
    public ProductReviewResponse get(Long id) {
        return ProductReviewResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<ProductReviewResponse> listByProduct(Long productId, Pageable pageable) {
        Pageable sortedPageable = pageable.getSort().isSorted()
                ? pageable
                : org.springframework.data.domain.PageRequest.of(
                        pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "createdAt"));
        return repository.findByProductId(productId, sortedPageable).map(ProductReviewResponse::from);
    }

    public ProductReviewResponse update(Long id, UpdateProductReviewRequest request) {
        ProductReview review = findOrThrow(id);
        if (!review.getOrder().getCustomer().getId().equals(request.customerId())) {
            throw new IllegalArgumentException("Customer is not the owner of this order");
        }
        review.setRating(request.rating());
        review.setComment(request.comment());
        return ProductReviewResponse.from(repository.save(review));
    }

    public void delete(Long id, Long customerId) {
        ProductReview review = findOrThrow(id);
        if (!review.getOrder().getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("Customer is not the owner of this order");
        }
        repository.delete(review);
    }

    private ProductReview findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("ProductReview", id));
    }

    private Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new NotFoundException("Order", id));
    }
}
