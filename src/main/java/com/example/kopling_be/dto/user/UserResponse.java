package com.example.kopling_be.dto.user;

import com.example.kopling_be.entity.User;
import com.example.kopling_be.entity.enums.UserRole;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String phoneNumber,
        String name,
        String email,
        UserRole role,
        String avatarUrl,
        Boolean isActive,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static UserResponse from(User u) {
        return new UserResponse(
                u.getId(), u.getPhoneNumber(), u.getName(), u.getEmail(),
                u.getRole(), u.getAvatarUrl(), u.getIsActive(),
                u.getCreatedAt(), u.getUpdatedAt()
        );
    }
}
