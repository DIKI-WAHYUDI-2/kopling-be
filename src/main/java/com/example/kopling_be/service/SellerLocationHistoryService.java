package com.example.kopling_be.service;

import com.example.kopling_be.dto.sellerlocationhistory.SellerLocationHistoryCreateRequest;
import com.example.kopling_be.dto.sellerlocationhistory.SellerLocationHistoryResponse;
import com.example.kopling_be.dto.sellerlocationhistory.SellerLocationHistoryUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface SellerLocationHistoryService {
    SellerLocationHistoryResponse create(SellerLocationHistoryCreateRequest request);
    SellerLocationHistoryResponse getById(Long id);
    Page<SellerLocationHistoryResponse> getAll(Pageable pageable);
    Page<SellerLocationHistoryResponse> getBySeller(UUID sellerId, Pageable pageable);
    SellerLocationHistoryResponse getLatestBySeller(UUID sellerId);
    SellerLocationHistoryResponse update(Long id, SellerLocationHistoryUpdateRequest request);
    void delete(Long id);
}
