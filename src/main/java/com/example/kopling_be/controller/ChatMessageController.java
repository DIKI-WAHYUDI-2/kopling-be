package com.example.kopling_be.controller;

import com.example.kopling_be.dto.chatmessage.ChatMessageCreateRequest;
import com.example.kopling_be.dto.chatmessage.ChatMessageResponse;
import com.example.kopling_be.dto.chatmessage.ChatMessageUpdateRequest;
import com.example.kopling_be.service.ChatMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/chat-messages")
@RequiredArgsConstructor
public class ChatMessageController {

    private final ChatMessageService chatMessageService;

    @PostMapping
    public ResponseEntity<ChatMessageResponse> create(@Valid @RequestBody ChatMessageCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chatMessageService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatMessageResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(chatMessageService.getById(id));
    }

    /**
     * Filter opsional lewat ?roomId= (diurutkan kronologis, dari yang paling lama).
     * Kalau nggak dikirim, balikin semua chat message (paged).
     */
    @GetMapping
    public ResponseEntity<Page<ChatMessageResponse>> getAll(
            @RequestParam(required = false) UUID roomId,
            Pageable pageable) {
        if (roomId != null) {
            return ResponseEntity.ok(chatMessageService.getByRoom(roomId, pageable));
        }
        return ResponseEntity.ok(chatMessageService.getAll(pageable));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> countUnread(@RequestParam UUID roomId) {
        return ResponseEntity.ok(chatMessageService.countUnreadInRoom(roomId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChatMessageResponse> update(@PathVariable UUID id,
                                                       @Valid @RequestBody ChatMessageUpdateRequest request) {
        return ResponseEntity.ok(chatMessageService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        chatMessageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
