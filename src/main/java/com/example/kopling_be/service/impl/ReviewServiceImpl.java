package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.review.ReviewCreateRequest;
import com.example.kopling_be.dto.review.ReviewResponse;
import com.example.kopling_be.dto.review.ReviewUpdateRequest;
import com.example.kopling_be.entity.Order;
import com.example.kopling_be.entity.Review;
import com.example.kopling_be.entity.SellerProfile;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.DuplicateResourceException;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.OrderRepository;
import com.example.kopling_be.repository.ReviewRepository;
import com.example.kopling_be.repository.SellerProfileRepository;
import com.example.kopling_be.repository.UserRepository;
import com.example.kopling_be.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final SellerProfileRepository sellerProfileRepository;

    @Override
    public ReviewResponse create(ReviewCreateRequest request) {
        if (reviewRepository.existsByOrderId(request.orderId())) {
            throw new DuplicateResourceException(
                    "Order " + request.orderId() + " sudah punya review");
        }

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order tidak ditemukan: " + request.orderId()));

        User buyer = userRepository.findById(request.buyerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Buyer (user) tidak ditemukan: " + request.buyerId()));

        SellerProfile seller = sellerProfileRepository.findById(request.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller profile tidak ditemukan: " + request.sellerId()));

        Review review = Review.builder()
                .order(order)
                .buyer(buyer)
                .seller(seller)
                .rating(request.rating())
                .comment(request.comment())
                .build();

        Review saved = reviewRepository.save(review);
        recalcSellerRating(seller.getId());

        return ReviewResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewResponse getById(UUID id) {
        return ReviewResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getAll(Pageable pageable) {
        return reviewRepository.findAll(pageable).map(ReviewResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getBySeller(UUID sellerId, Pageable pageable) {
        return reviewRepository.findBySellerId(sellerId, pageable).map(ReviewResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getByBuyer(UUID buyerId, Pageable pageable) {
        return reviewRepository.findByBuyerId(buyerId, pageable).map(ReviewResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewResponse getByOrder(UUID orderId) {
        return reviewRepository.findByOrderId(orderId)
                .map(ReviewResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review untuk order " + orderId + " tidak ditemukan"));
    }

    @Override
    public ReviewResponse update(UUID id, ReviewUpdateRequest request) {
        Review review = findEntity(id);

        boolean ratingChanged = request.rating() != null;
        if (ratingChanged) review.setRating(request.rating());
        if (request.comment() != null) review.setComment(request.comment());

        Review saved = reviewRepository.save(review);

        if (ratingChanged) {
            recalcSellerRating(saved.getSeller().getId());
        }

        return ReviewResponse.from(saved);
    }

    @Override
    public void delete(UUID id) {
        Review review = findEntity(id);
        UUID sellerId = review.getSeller().getId();

        reviewRepository.delete(review);
        recalcSellerRating(sellerId);
    }

    private Review findEntity(UUID id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review tidak ditemukan: " + id));
    }

    /**
     * Sinkronin rating_avg & rating_count di seller_profiles setiap kali review
     * dibuat/diubah ratingnya/dihapus, biar data agregat selalu akurat.
     */
    private void recalcSellerRating(UUID sellerId) {
        SellerProfile seller = sellerProfileRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile tidak ditemukan: " + sellerId));

        long count = reviewRepository.countBySellerId(sellerId);
        BigDecimal avg = count == 0
                ? BigDecimal.ZERO
                : reviewRepository.averageRatingBySeller(sellerId).setScale(1, RoundingMode.HALF_UP);

        seller.setRatingAvg(avg);
        seller.setRatingCount((int) count);
        sellerProfileRepository.save(seller);
    }
}
