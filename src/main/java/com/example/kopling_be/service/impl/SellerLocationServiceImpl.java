package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.sellerlocation.SellerLocationCreateRequest;
import com.example.kopling_be.dto.sellerlocation.SellerExploreResponse;
import com.example.kopling_be.dto.sellerlocation.SellerLocationResponse;
import com.example.kopling_be.dto.sellerlocation.SellerLocationUpdateRequest;
import com.example.kopling_be.entity.SellerLocation;
import com.example.kopling_be.entity.SellerProfile;
import com.example.kopling_be.exception.DuplicateResourceException;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.ProductRepository;
import com.example.kopling_be.repository.SellerLocationRepository;
import com.example.kopling_be.repository.SellerProfileRepository;
import com.example.kopling_be.service.SellerLocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SellerLocationServiceImpl implements SellerLocationService {

    private final SellerLocationRepository sellerLocationRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final ProductRepository productRepository;

    @Override
    public SellerLocationResponse create(SellerLocationCreateRequest request) {
        if (sellerLocationRepository.existsById(request.sellerId())) {
            throw new DuplicateResourceException(
                    "Seller " + request.sellerId() + " sudah punya location. Pakai PUT buat update.");
        }

        SellerProfile seller = sellerProfileRepository.findById(request.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller profile tidak ditemukan: " + request.sellerId()));

        SellerLocation location = SellerLocation.builder()
                .seller(seller)
                .latitude(request.latitude())
                .longitude(request.longitude())
                .build();

        return SellerLocationResponse.from(sellerLocationRepository.save(location));
    }

    @Override
    @Transactional(readOnly = true)
    public SellerLocationResponse getBySellerId(UUID sellerId) {
        return SellerLocationResponse.from(findEntity(sellerId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SellerLocationResponse> getAll(Pageable pageable) {
        return sellerLocationRepository.findAll(pageable).map(SellerLocationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SellerExploreResponse> getAllForExplore(Pageable pageable) {
        Page<SellerLocation> locations = sellerLocationRepository.findAll(pageable);

        List<UUID> sellerIds = locations.getContent().stream()
                .map(SellerLocation::getSellerId)
                .collect(Collectors.toList());

        // Satu query buat harga termurah semua seller di page ini, bukan
        // query per-seller (N+1).
        Map<UUID, BigDecimal> priceStartBySellerId = sellerIds.isEmpty()
                ? Map.of()
                : productRepository.findMinPriceBySellerIds(sellerIds).stream()
                        .collect(Collectors.toMap(
                                row -> (UUID) row[0],
                                row -> (BigDecimal) row[1]
                        ));

        return locations.map(location -> SellerExploreResponse.from(
                location,
                priceStartBySellerId.get(location.getSellerId()) // null kalau belum ada produk aktif
        ));
    }

    @Override
    public SellerLocationResponse update(UUID sellerId, SellerLocationUpdateRequest request) {
        SellerLocation location = findEntity(sellerId);

        if (request.latitude() != null) location.setLatitude(request.latitude());
        if (request.longitude() != null) location.setLongitude(request.longitude());

        return SellerLocationResponse.from(sellerLocationRepository.save(location));
    }

    @Override
    public void delete(UUID sellerId) {
        if (!sellerLocationRepository.existsById(sellerId)) {
            throw new ResourceNotFoundException("Seller location tidak ditemukan buat seller: " + sellerId);
        }
        sellerLocationRepository.deleteById(sellerId);
    }

    private SellerLocation findEntity(UUID sellerId) {
        return sellerLocationRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller location tidak ditemukan buat seller: " + sellerId));
    }
}
