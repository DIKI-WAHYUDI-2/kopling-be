package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.chatroom.ChatRoomCreateRequest;
import com.example.kopling_be.dto.chatroom.ChatRoomResponse;
import com.example.kopling_be.dto.chatroom.ChatRoomUpdateRequest;
import com.example.kopling_be.entity.ChatRoom;
import com.example.kopling_be.entity.Order;
import com.example.kopling_be.entity.SellerProfile;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.DuplicateResourceException;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.ChatRoomRepository;
import com.example.kopling_be.repository.OrderRepository;
import com.example.kopling_be.repository.SellerProfileRepository;
import com.example.kopling_be.repository.UserRepository;
import com.example.kopling_be.service.ChatRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatRoomServiceImpl implements ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final OrderRepository orderRepository;

    @Override
    public ChatRoomResponse create(ChatRoomCreateRequest request) {
        if (chatRoomRepository.existsByBuyerIdAndSellerId(request.buyerId(), request.sellerId())) {
            throw new DuplicateResourceException(
                    "Chat room untuk buyer " + request.buyerId() + " dan seller " + request.sellerId()
                            + " sudah ada. Ambil room yang sudah ada lewat GET /api/chat-rooms?buyerId=..&sellerId=..");
        }

        User buyer = userRepository.findById(request.buyerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Buyer (user) tidak ditemukan: " + request.buyerId()));

        SellerProfile seller = sellerProfileRepository.findById(request.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller profile tidak ditemukan: " + request.sellerId()));

        Order order = null;
        if (request.orderId() != null) {
            order = orderRepository.findById(request.orderId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Order tidak ditemukan: " + request.orderId()));
        }

        ChatRoom room = ChatRoom.builder()
                .buyer(buyer)
                .seller(seller)
                .order(order)
                .build();

        return ChatRoomResponse.from(chatRoomRepository.save(room));
    }

    @Override
    @Transactional(readOnly = true)
    public ChatRoomResponse getById(UUID id) {
        return ChatRoomResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChatRoomResponse> getAll(Pageable pageable) {
        return chatRoomRepository.findAll(pageable).map(ChatRoomResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChatRoomResponse> getByBuyer(UUID buyerId, Pageable pageable) {
        return chatRoomRepository.findByBuyerId(buyerId, pageable).map(ChatRoomResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChatRoomResponse> getBySeller(UUID sellerId, Pageable pageable) {
        return chatRoomRepository.findBySellerId(sellerId, pageable).map(ChatRoomResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChatRoomResponse> getByOrder(UUID orderId, Pageable pageable) {
        return chatRoomRepository.findByOrderId(orderId, pageable).map(ChatRoomResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public ChatRoomResponse getByBuyerAndSeller(UUID buyerId, UUID sellerId) {
        return chatRoomRepository.findByBuyerIdAndSellerId(buyerId, sellerId)
                .map(ChatRoomResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Chat room untuk buyer " + buyerId + " dan seller " + sellerId + " tidak ditemukan"));
    }

    @Override
    public ChatRoomResponse update(UUID id, ChatRoomUpdateRequest request) {
        ChatRoom room = findEntity(id);

        if (request.orderId() != null) {
            Order order = orderRepository.findById(request.orderId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Order tidak ditemukan: " + request.orderId()));
            room.setOrder(order);
        }

        return ChatRoomResponse.from(chatRoomRepository.save(room));
    }

    @Override
    public void delete(UUID id) {
        if (!chatRoomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Chat room tidak ditemukan: " + id);
        }
        chatRoomRepository.deleteById(id);
    }

    private ChatRoom findEntity(UUID id) {
        return chatRoomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chat room tidak ditemukan: " + id));
    }
}
