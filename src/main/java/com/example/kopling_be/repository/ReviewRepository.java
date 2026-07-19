package com.example.kopling_be.repository;

import com.example.kopling_be.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    Page<Review> findBySellerId(UUID sellerId, Pageable pageable);
    Page<Review> findByBuyerId(UUID buyerId, Pageable pageable);
    Optional<Review> findByOrderId(UUID orderId);
    boolean existsByOrderId(UUID orderId);
    long countBySellerId(UUID sellerId);

    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.seller.id = :sellerId")
    BigDecimal averageRatingBySeller(@Param("sellerId") UUID sellerId);
}
