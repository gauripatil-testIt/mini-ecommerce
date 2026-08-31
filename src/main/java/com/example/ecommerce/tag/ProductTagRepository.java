package com.example.ecommerce.tag;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductTagRepository extends JpaRepository<ProductTag, Long> {

    List<ProductTag> findByProductId(Long productId);

    Optional<ProductTag> findByIdAndProductId(Long id, Long productId);

    boolean existsByProductIdAndTagTextIgnoreCase(Long productId, String tagText);

    long countByProductId(Long productId);
}
