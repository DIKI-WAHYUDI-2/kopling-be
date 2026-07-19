package com.example.kopling_be.service;

import com.example.kopling_be.dto.favorite.FavoriteCreateRequest;
import com.example.kopling_be.dto.favorite.FavoriteResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FavoriteService {
    FavoriteResponse create(FavoriteCreateRequest request);
    FavoriteResponse getById(UUID id);
    Page<FavoriteResponse> getAll(Pageable pageable);
    Page<FavoriteResponse> getByBuyer(UUID buyerId, Pageable pageable);
    Page<FavoriteResponse> getBySeller(UUID sellerId, Pageable pageable);
    void delete(UUID id);
    void deleteByBuyerAndSeller(UUID buyerId, UUID sellerId);
}
