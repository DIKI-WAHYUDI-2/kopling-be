package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.order.OrderCreateRequest;
import com.example.kopling_be.dto.order.OrderResponse;
import com.example.kopling_be.dto.order.OrderUpdateRequest;
import com.example.kopling_be.entity.Address;
import com.example.kopling_be.entity.Order;
import com.example.kopling_be.entity.SellerProfile;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.entity.enums.OrderStatus;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.AddressRepository;
import com.example.kopling_be.repository.OrderRepository;
import com.example.kopling_be.repository.SellerProfileRepository;
import com.example.kopling_be.repository.UserRepository;
import com.example.kopling_be.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final AddressRepository addressRepository;

    @Override
    public OrderResponse create(OrderCreateRequest request) {
        User buyer = userRepository.findById(request.buyerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Buyer (user) tidak ditemukan: " + request.buyerId()));

        SellerProfile seller = sellerProfileRepository.findById(request.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller profile tidak ditemukan: " + request.sellerId()));

        BigDecimal serviceFee = request.serviceFee() != null ? request.serviceFee() : BigDecimal.ZERO;
        BigDecimal total = request.subtotal().add(serviceFee);

        Address deliveryAddress = null;
        if (request.deliveryAddressId() != null) {
            deliveryAddress = addressRepository.findById(request.deliveryAddressId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Address tidak ditemukan: " + request.deliveryAddressId()));
        }

        Order order = Order.builder()
                .orderCode(generateOrderCode())
                .buyer(buyer)
                .seller(seller)
                .orderType(request.orderType())
                .subtotal(request.subtotal())
                .serviceFee(serviceFee)
                .total(total)
                .notes(request.notes())
                .deliveryAddress(deliveryAddress)
                .status(OrderStatus.menunggu_bayar)
                .build();

        return OrderResponse.from(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(UUID id) {
        return OrderResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAll(Pageable pageable) {
        return orderRepository.findAll(pageable).map(OrderResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getByBuyer(UUID buyerId, Pageable pageable) {
        return orderRepository.findByBuyerId(buyerId, pageable).map(OrderResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getBySeller(UUID sellerId, Pageable pageable) {
        return orderRepository.findBySellerId(sellerId, pageable).map(OrderResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getByStatus(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable).map(OrderResponse::from);
    }

    @Override
    public OrderResponse update(UUID id, OrderUpdateRequest request) {
        Order order = findEntity(id);

        if (request.status() != null) order.setStatus(request.status());
        if (request.orderType() != null) order.setOrderType(request.orderType());
        if (request.notes() != null) order.setNotes(request.notes());
        if (request.deliveryAddressId() != null) {
            Address deliveryAddress = addressRepository.findById(request.deliveryAddressId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Address tidak ditemukan: " + request.deliveryAddressId()));
            order.setDeliveryAddress(deliveryAddress);
        }

        boolean amountsChanged = request.subtotal() != null || request.serviceFee() != null;
        if (request.subtotal() != null) order.setSubtotal(request.subtotal());
        if (request.serviceFee() != null) order.setServiceFee(request.serviceFee());

        if (request.total() != null) {
            order.setTotal(request.total());
        } else if (amountsChanged) {
            order.setTotal(order.getSubtotal().add(order.getServiceFee()));
        }

        return OrderResponse.from(orderRepository.save(order));
    }

    @Override
    public void delete(UUID id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order tidak ditemukan: " + id);
        }
        orderRepository.deleteById(id);
    }

    private Order findEntity(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order tidak ditemukan: " + id));
    }

    private String generateOrderCode() {
        String code;
        do {
            String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
            String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            code = "ORD" + datePart + randomPart;
        } while (orderRepository.existsByOrderCode(code));
        return code;
    }
}
