package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.orderitem.OrderItemCreateRequest;
import com.example.kopling_be.dto.orderitem.OrderItemResponse;
import com.example.kopling_be.dto.orderitem.OrderItemUpdateRequest;
import com.example.kopling_be.entity.Order;
import com.example.kopling_be.entity.OrderItem;
import com.example.kopling_be.entity.Product;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.OrderItemRepository;
import com.example.kopling_be.repository.OrderRepository;
import com.example.kopling_be.repository.ProductRepository;
import com.example.kopling_be.service.OrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderItemServiceImpl implements OrderItemService {

    private static final short DEFAULT_QUANTITY = 1;

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Override
    public OrderItemResponse create(OrderItemCreateRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order tidak ditemukan: " + request.orderId()));

        Product product = null;
        if (request.productId() != null) {
            product = productRepository.findById(request.productId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product tidak ditemukan: " + request.productId()));
        }

        Short quantity = request.quantity() != null ? request.quantity() : DEFAULT_QUANTITY;
        BigDecimal subtotal = request.subtotal() != null
                ? request.subtotal()
                : request.priceSnapshot().multiply(BigDecimal.valueOf(quantity));

        OrderItem item = OrderItem.builder()
                .order(order)
                .product(product)
                .productNameSnapshot(request.productNameSnapshot())
                .priceSnapshot(request.priceSnapshot())
                .quantity(quantity)
                .subtotal(subtotal)
                .build();

        return OrderItemResponse.from(orderItemRepository.save(item));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderItemResponse getById(UUID id) {
        return OrderItemResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderItemResponse> getAll(Pageable pageable) {
        return orderItemRepository.findAll(pageable).map(OrderItemResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderItemResponse> getByOrder(UUID orderId, Pageable pageable) {
        return orderItemRepository.findByOrderId(orderId, pageable).map(OrderItemResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderItemResponse> getByProduct(UUID productId, Pageable pageable) {
        return orderItemRepository.findByProductId(productId, pageable).map(OrderItemResponse::from);
    }

    @Override
    public OrderItemResponse update(UUID id, OrderItemUpdateRequest request) {
        OrderItem item = findEntity(id);

        if (request.productId() != null) {
            Product product = productRepository.findById(request.productId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product tidak ditemukan: " + request.productId()));
            item.setProduct(product);
        }
        if (request.productNameSnapshot() != null) item.setProductNameSnapshot(request.productNameSnapshot());

        boolean amountsChanged = request.priceSnapshot() != null || request.quantity() != null;
        if (request.priceSnapshot() != null) item.setPriceSnapshot(request.priceSnapshot());
        if (request.quantity() != null) item.setQuantity(request.quantity());

        if (request.subtotal() != null) {
            item.setSubtotal(request.subtotal());
        } else if (amountsChanged) {
            item.setSubtotal(item.getPriceSnapshot().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        return OrderItemResponse.from(orderItemRepository.save(item));
    }

    @Override
    public void delete(UUID id) {
        if (!orderItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order item tidak ditemukan: " + id);
        }
        orderItemRepository.deleteById(id);
    }

    private OrderItem findEntity(UUID id) {
        return orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order item tidak ditemukan: " + id));
    }
}
