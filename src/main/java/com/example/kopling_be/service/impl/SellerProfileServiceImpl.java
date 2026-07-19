package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.seller.SellerProfileCreateRequest;
import com.example.kopling_be.dto.seller.SellerProfileResponse;
import com.example.kopling_be.dto.seller.SellerProfileUpdateRequest;
import com.example.kopling_be.entity.SellerProfile;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.DuplicateResourceException;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.SellerProfileRepository;
import com.example.kopling_be.repository.UserRepository;
import com.example.kopling_be.service.SellerProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SellerProfileServiceImpl implements SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;
    private final UserRepository userRepository;

    @Override
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User tidak ditemukan: " + request.userId()));

        if (sellerProfileRepository.existsByUserId(user.getId())) {
            throw new DuplicateResourceException(
                    "User ini sudah punya seller profile: " + user.getId());
        }

        SellerProfile profile = SellerProfile.builder()
                .user(user)
                .storeName(request.storeName())
                .description(request.description())
                .photoUrl(request.photoUrl())
                .bisaAntar(request.bisaAntar() != null ? request.bisaAntar() : false)
                .bisaJemput(request.bisaJemput() != null ? request.bisaJemput() : false)
                .build();

        return SellerProfileResponse.from(sellerProfileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public SellerProfileResponse getById(UUID id) {
        return SellerProfileResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public SellerProfileResponse getByUserId(UUID userId) {
        SellerProfile profile = sellerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller profile untuk user tidak ditemukan: " + userId));
        return SellerProfileResponse.from(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SellerProfileResponse> getAll(Pageable pageable) {
        return sellerProfileRepository.findAll(pageable).map(SellerProfileResponse::from);
    }

    @Override
    public SellerProfileResponse update(UUID id, SellerProfileUpdateRequest request) {
        SellerProfile profile = findEntity(id);

        if (request.storeName() != null) profile.setStoreName(request.storeName());
        if (request.description() != null) profile.setDescription(request.description());
        if (request.photoUrl() != null) profile.setPhotoUrl(request.photoUrl());
        if (request.isOpen() != null) profile.setIsOpen(request.isOpen());
        if (request.bisaAntar() != null) profile.setBisaAntar(request.bisaAntar());
        if (request.bisaJemput() != null) profile.setBisaJemput(request.bisaJemput());

        return SellerProfileResponse.from(sellerProfileRepository.save(profile));
    }

    @Override
    public void delete(UUID id) {
        if (!sellerProfileRepository.existsById(id)) {
            throw new ResourceNotFoundException("Seller profile tidak ditemukan: " + id);
        }
        sellerProfileRepository.deleteById(id);
    }

    private SellerProfile findEntity(UUID id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller profile tidak ditemukan: " + id));
    }
}
