package com.example.kopling_be.service;

import com.example.kopling_be.dto.sellerlocation.SellerLocationCreateRequest;
import com.example.kopling_be.dto.sellerlocation.SellerExploreResponse;
import com.example.kopling_be.dto.sellerlocation.SellerLocationResponse;
import com.example.kopling_be.dto.sellerlocation.SellerLocationUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface SellerLocationService {
    SellerLocationResponse create(SellerLocationCreateRequest request);
    SellerLocationResponse getBySellerId(UUID sellerId);
    Page<SellerLocationResponse> getAll(Pageable pageable);

    /**
     * Buat halaman Explore FE: gabungan lokasi + profil toko + harga termurah
     * produk aktif, dalam satu response per seller.
     */
    Page<SellerExploreResponse> getAllForExplore(Pageable pageable);

    SellerLocationResponse update(UUID sellerId, SellerLocationUpdateRequest request);
    void delete(UUID sellerId);
}
