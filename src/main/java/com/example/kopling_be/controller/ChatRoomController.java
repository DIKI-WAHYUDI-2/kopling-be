package com.example.kopling_be.controller;

import com.example.kopling_be.dto.chatroom.ChatRoomCreateRequest;
import com.example.kopling_be.dto.chatroom.ChatRoomResponse;
import com.example.kopling_be.dto.chatroom.ChatRoomUpdateRequest;
import com.example.kopling_be.service.ChatRoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/chat-rooms")
@RequiredArgsConstructor
public class ChatRoomController {

    private final ChatRoomService chatRoomService;

    @PostMapping
    public ResponseEntity<ChatRoomResponse> create(@Valid @RequestBody ChatRoomCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chatRoomService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatRoomResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(chatRoomService.getById(id));
    }

    /**
     * Lookup room spesifik lewat pasangan unik buyerId + sellerId.
     * Berguna buat cek "udah ada room belum" sebelum bikin baru.
     */
    @GetMapping("/find")
    public ResponseEntity<ChatRoomResponse> getByBuyerAndSeller(
            @RequestParam UUID buyerId,
            @RequestParam UUID sellerId) {
        return ResponseEntity.ok(chatRoomService.getByBuyerAndSeller(buyerId, sellerId));
    }

    /**
     * Filter opsional: pakai salah satu query param aja (buyerId, sellerId, atau orderId).
     * Kalau nggak ada yang dikirim, balikin semua chat room (paged).
     */
    @GetMapping
    public ResponseEntity<Page<ChatRoomResponse>> getAll(
            @RequestParam(required = false) UUID buyerId,
            @RequestParam(required = false) UUID sellerId,
            @RequestParam(required = false) UUID orderId,
            Pageable pageable) {
        if (buyerId != null) {
            return ResponseEntity.ok(chatRoomService.getByBuyer(buyerId, pageable));
        }
        if (sellerId != null) {
            return ResponseEntity.ok(chatRoomService.getBySeller(sellerId, pageable));
        }
        if (orderId != null) {
            return ResponseEntity.ok(chatRoomService.getByOrder(orderId, pageable));
        }
        return ResponseEntity.ok(chatRoomService.getAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChatRoomResponse> update(@PathVariable UUID id,
                                                    @Valid @RequestBody ChatRoomUpdateRequest request) {
        return ResponseEntity.ok(chatRoomService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        chatRoomService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
