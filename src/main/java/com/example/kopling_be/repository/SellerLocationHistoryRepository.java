package com.example.kopling_be.repository;

import com.example.kopling_be.entity.SellerLocationHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SellerLocationHistoryRepository extends JpaRepository<SellerLocationHistory, Long> {
    Page<SellerLocationHistory> findBySellerId(UUID sellerId, Pageable pageable);
    Optional<SellerLocationHistory> findTopBySellerIdOrderByRecordedAtDesc(UUID sellerId);
}
