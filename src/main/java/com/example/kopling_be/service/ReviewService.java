package com.example.kopling_be.service;

import com.example.kopling_be.dto.review.ReviewCreateRequest;
import com.example.kopling_be.dto.review.ReviewResponse;
import com.example.kopling_be.dto.review.ReviewUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ReviewService {
    ReviewResponse create(ReviewCreateRequest request);
    ReviewResponse getById(UUID id);
    Page<ReviewResponse> getAll(Pageable pageable);
    Page<ReviewResponse> getBySeller(UUID sellerId, Pageable pageable);
    Page<ReviewResponse> getByBuyer(UUID buyerId, Pageable pageable);
    ReviewResponse getByOrder(UUID orderId);
    ReviewResponse update(UUID id, ReviewUpdateRequest request);
    void delete(UUID id);
}
