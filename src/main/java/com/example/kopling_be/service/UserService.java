package com.example.kopling_be.service;

import com.example.kopling_be.dto.user.UserCreateRequest;
import com.example.kopling_be.dto.user.UserResponse;
import com.example.kopling_be.dto.user.UserUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {
    UserResponse create(UserCreateRequest request);
    UserResponse getById(UUID id);
    Page<UserResponse> getAll(Pageable pageable);
    UserResponse update(UUID id, UserUpdateRequest request);
    void delete(UUID id);
}
