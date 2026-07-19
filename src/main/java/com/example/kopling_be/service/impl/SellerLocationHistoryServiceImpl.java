package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.sellerlocationhistory.SellerLocationHistoryCreateRequest;
import com.example.kopling_be.dto.sellerlocationhistory.SellerLocationHistoryResponse;
import com.example.kopling_be.dto.sellerlocationhistory.SellerLocationHistoryUpdateRequest;
import com.example.kopling_be.entity.SellerLocationHistory;
import com.example.kopling_be.entity.SellerProfile;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.SellerLocationHistoryRepository;
import com.example.kopling_be.repository.SellerProfileRepository;
import com.example.kopling_be.service.SellerLocationHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SellerLocationHistoryServiceImpl implements SellerLocationHistoryService {

    private final SellerLocationHistoryRepository sellerLocationHistoryRepository;
    private final SellerProfileRepository sellerProfileRepository;

    @Override
    public SellerLocationHistoryResponse create(SellerLocationHistoryCreateRequest request) {
        SellerProfile seller = sellerProfileRepository.findById(request.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller profile tidak ditemukan: " + request.sellerId()));

        SellerLocationHistory history = SellerLocationHistory.builder()
                .seller(seller)
                .latitude(request.latitude())
                .longitude(request.longitude())
                .recordedAt(request.recordedAt())
                .build();

        return SellerLocationHistoryResponse.from(sellerLocationHistoryRepository.save(history));
    }

    @Override
    @Transactional(readOnly = true)
    public SellerLocationHistoryResponse getById(Long id) {
        return SellerLocationHistoryResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SellerLocationHistoryResponse> getAll(Pageable pageable) {
        return sellerLocationHistoryRepository.findAll(pageable).map(SellerLocationHistoryResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SellerLocationHistoryResponse> getBySeller(UUID sellerId, Pageable pageable) {
        return sellerLocationHistoryRepository.findBySellerId(sellerId, pageable)
                .map(SellerLocationHistoryResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public SellerLocationHistoryResponse getLatestBySeller(UUID sellerId) {
        return sellerLocationHistoryRepository.findTopBySellerIdOrderByRecordedAtDesc(sellerId)
                .map(SellerLocationHistoryResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Belum ada location history untuk seller: " + sellerId));
    }

    @Override
    public SellerLocationHistoryResponse update(Long id, SellerLocationHistoryUpdateRequest request) {
        SellerLocationHistory history = findEntity(id);

        if (request.latitude() != null) history.setLatitude(request.latitude());
        if (request.longitude() != null) history.setLongitude(request.longitude());
        if (request.recordedAt() != null) history.setRecordedAt(request.recordedAt());

        return SellerLocationHistoryResponse.from(sellerLocationHistoryRepository.save(history));
    }

    @Override
    public void delete(Long id) {
        if (!sellerLocationHistoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Seller location history tidak ditemukan: " + id);
        }
        sellerLocationHistoryRepository.deleteById(id);
    }

    private SellerLocationHistory findEntity(Long id) {
        return sellerLocationHistoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller location history tidak ditemukan: " + id));
    }
}
