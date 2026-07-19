package com.example.kopling_be.service;

import com.example.kopling_be.dto.product.ProductCreateRequest;
import com.example.kopling_be.dto.product.ProductResponse;
import com.example.kopling_be.dto.product.ProductUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ProductService {
    ProductResponse create(ProductCreateRequest request);
    ProductResponse getById(UUID id);
    Page<ProductResponse> getAll(Pageable pageable);
    Page<ProductResponse> getBySeller(UUID sellerId, Pageable pageable);
    ProductResponse update(UUID id, ProductUpdateRequest request);
    void delete(UUID id);
}
