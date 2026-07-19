package com.example.kopling_be.repository;

import com.example.kopling_be.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {
    Page<Favorite> findByBuyerId(UUID buyerId, Pageable pageable);
    Page<Favorite> findBySellerId(UUID sellerId, Pageable pageable);
    Optional<Favorite> findByBuyerIdAndSellerId(UUID buyerId, UUID sellerId);
    boolean existsByBuyerIdAndSellerId(UUID buyerId, UUID sellerId);
    void deleteByBuyerIdAndSellerId(UUID buyerId, UUID sellerId);
}
