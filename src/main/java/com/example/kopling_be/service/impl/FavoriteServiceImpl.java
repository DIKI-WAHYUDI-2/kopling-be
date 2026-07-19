package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.favorite.FavoriteCreateRequest;
import com.example.kopling_be.dto.favorite.FavoriteResponse;
import com.example.kopling_be.entity.Favorite;
import com.example.kopling_be.entity.SellerProfile;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.DuplicateResourceException;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.FavoriteRepository;
import com.example.kopling_be.repository.SellerProfileRepository;
import com.example.kopling_be.repository.UserRepository;
import com.example.kopling_be.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final SellerProfileRepository sellerProfileRepository;

    @Override
    public FavoriteResponse create(FavoriteCreateRequest request) {
        if (favoriteRepository.existsByBuyerIdAndSellerId(request.buyerId(), request.sellerId())) {
            throw new DuplicateResourceException(
                    "Seller " + request.sellerId() + " sudah difavoritkan oleh buyer " + request.buyerId());
        }

        User buyer = userRepository.findById(request.buyerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Buyer (user) tidak ditemukan: " + request.buyerId()));

        SellerProfile seller = sellerProfileRepository.findById(request.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller profile tidak ditemukan: " + request.sellerId()));

        Favorite favorite = Favorite.builder()
                .buyer(buyer)
                .seller(seller)
                .build();

        return FavoriteResponse.from(favoriteRepository.save(favorite));
    }

    @Override
    @Transactional(readOnly = true)
    public FavoriteResponse getById(UUID id) {
        return FavoriteResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FavoriteResponse> getAll(Pageable pageable) {
        return favoriteRepository.findAll(pageable).map(FavoriteResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FavoriteResponse> getByBuyer(UUID buyerId, Pageable pageable) {
        return favoriteRepository.findByBuyerId(buyerId, pageable).map(FavoriteResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FavoriteResponse> getBySeller(UUID sellerId, Pageable pageable) {
        return favoriteRepository.findBySellerId(sellerId, pageable).map(FavoriteResponse::from);
    }

    @Override
    public void delete(UUID id) {
        if (!favoriteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Favorite tidak ditemukan: " + id);
        }
        favoriteRepository.deleteById(id);
    }

    @Override
    public void deleteByBuyerAndSeller(UUID buyerId, UUID sellerId) {
        if (!favoriteRepository.existsByBuyerIdAndSellerId(buyerId, sellerId)) {
            throw new ResourceNotFoundException(
                    "Favorite untuk buyer " + buyerId + " dan seller " + sellerId + " tidak ditemukan");
        }
        favoriteRepository.deleteByBuyerIdAndSellerId(buyerId, sellerId);
    }

    private Favorite findEntity(UUID id) {
        return favoriteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite tidak ditemukan: " + id));
    }
}
