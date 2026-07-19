package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.chatmessage.ChatMessageCreateRequest;
import com.example.kopling_be.dto.chatmessage.ChatMessageResponse;
import com.example.kopling_be.dto.chatmessage.ChatMessageUpdateRequest;
import com.example.kopling_be.entity.ChatMessage;
import com.example.kopling_be.entity.ChatRoom;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.ChatMessageRepository;
import com.example.kopling_be.repository.ChatRoomRepository;
import com.example.kopling_be.repository.UserRepository;
import com.example.kopling_be.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatMessageServiceImpl implements ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;

    @Override
    public ChatMessageResponse create(ChatMessageCreateRequest request) {
        ChatRoom room = chatRoomRepository.findById(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Chat room tidak ditemukan: " + request.roomId()));

        User sender = userRepository.findById(request.senderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sender (user) tidak ditemukan: " + request.senderId()));

        ChatMessage message = ChatMessage.builder()
                .room(room)
                .sender(sender)
                .messageText(request.messageText())
                .isRead(false)
                .build();

        return ChatMessageResponse.from(chatMessageRepository.save(message));
    }

    @Override
    @Transactional(readOnly = true)
    public ChatMessageResponse getById(UUID id) {
        return ChatMessageResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChatMessageResponse> getAll(Pageable pageable) {
        return chatMessageRepository.findAll(pageable).map(ChatMessageResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChatMessageResponse> getByRoom(UUID roomId, Pageable pageable) {
        return chatMessageRepository.findByRoomIdOrderByCreatedAtAsc(roomId, pageable)
                .map(ChatMessageResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnreadInRoom(UUID roomId) {
        return chatMessageRepository.countByRoomIdAndIsReadFalse(roomId);
    }

    @Override
    public ChatMessageResponse update(UUID id, ChatMessageUpdateRequest request) {
        ChatMessage message = findEntity(id);

        if (request.isRead() != null) message.setIsRead(request.isRead());

        return ChatMessageResponse.from(chatMessageRepository.save(message));
    }

    @Override
    public void delete(UUID id) {
        if (!chatMessageRepository.existsById(id)) {
            throw new ResourceNotFoundException("Chat message tidak ditemukan: " + id);
        }
        chatMessageRepository.deleteById(id);
    }

    private ChatMessage findEntity(UUID id) {
        return chatMessageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chat message tidak ditemukan: " + id));
    }
}
