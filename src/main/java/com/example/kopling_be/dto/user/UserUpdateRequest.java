package com.example.kopling_be.dto.user;

import com.example.kopling_be.entity.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 */
public record UserUpdateRequest(
        @Size(max = 100) String name,
        @Email @Size(max = 150) String email,
        UserRole role,
        String avatarUrl,
        Boolean isActive
) {
}
