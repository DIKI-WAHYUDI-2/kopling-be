package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.product.ProductCreateRequest;
import com.example.kopling_be.dto.product.ProductResponse;
import com.example.kopling_be.dto.product.ProductUpdateRequest;
import com.example.kopling_be.entity.Product;
import com.example.kopling_be.entity.SellerProfile;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.ProductRepository;
import com.example.kopling_be.repository.SellerProfileRepository;
import com.example.kopling_be.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    @Override
    public ProductResponse create(ProductCreateRequest request) {
        SellerProfile seller = sellerProfileRepository.findById(request.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller profile tidak ditemukan: " + request.sellerId()));

        Product product = Product.builder()
                .seller(seller)
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .photoUrl(request.photoUrl())
                .category(request.category())
                .isAvailable(request.isAvailable() != null ? request.isAvailable() : true)
                .build();

        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(UUID id) {
        return ProductResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAll(Pageable pageable) {
        return productRepository.findAll(pageable).map(ProductResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getBySeller(UUID sellerId, Pageable pageable) {
        return productRepository.findBySellerId(sellerId, pageable).map(ProductResponse::from);
    }

    @Override
    public ProductResponse update(UUID id, ProductUpdateRequest request) {
        Product product = findEntity(id);

        if (request.name() != null) product.setName(request.name());
        if (request.description() != null) product.setDescription(request.description());
        if (request.price() != null) product.setPrice(request.price());
        if (request.photoUrl() != null) product.setPhotoUrl(request.photoUrl());
        if (request.category() != null) product.setCategory(request.category());
        if (request.isAvailable() != null) product.setIsAvailable(request.isAvailable());

        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    public void delete(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Produk tidak ditemukan: " + id);
        }
        productRepository.deleteById(id);
    }

    private Product findEntity(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk tidak ditemukan: " + id));
    }
}
