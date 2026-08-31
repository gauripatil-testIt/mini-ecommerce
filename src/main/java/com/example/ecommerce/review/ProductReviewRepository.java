package com.example.ecommerce.review;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    boolean existsByOrderIdAndProductId(Long orderId, Long productId);

    Optional<ProductReview> findByOrderIdAndProductId(Long orderId, Long productId);

    Page<ProductReview> findByProductId(Long productId, Pageable pageable);
}
