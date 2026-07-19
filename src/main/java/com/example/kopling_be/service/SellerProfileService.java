package com.example.kopling_be.service;

import com.example.kopling_be.dto.seller.SellerProfileCreateRequest;
import com.example.kopling_be.dto.seller.SellerProfileResponse;
import com.example.kopling_be.dto.seller.SellerProfileUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface SellerProfileService {
    SellerProfileResponse create(SellerProfileCreateRequest request);
    SellerProfileResponse getById(UUID id);
    SellerProfileResponse getByUserId(UUID userId);
    Page<SellerProfileResponse> getAll(Pageable pageable);
    SellerProfileResponse update(UUID id, SellerProfileUpdateRequest request);
    void delete(UUID id);
}
