package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.user.UserCreateRequest;
import com.example.kopling_be.dto.user.UserResponse;
import com.example.kopling_be.dto.user.UserUpdateRequest;
import com.example.kopling_be.entity.OtpVerification;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.DuplicateResourceException;
import com.example.kopling_be.exception.InvalidOtpException;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.OtpVerificationRepository;
import com.example.kopling_be.repository.UserRepository;
import com.example.kopling_be.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final OtpVerificationRepository otpVerificationRepository;

    @Override
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    "Email sudah terdaftar: " + request.email());
        }

        OtpVerification otp = otpVerificationRepository
                .findTopByEmailOrderByCreatedAtDesc(request.email())
                .orElseThrow(() -> new InvalidOtpException(
                        "Email belum diverifikasi OTP: " + request.email()));

        if (!Boolean.TRUE.equals(otp.getIsVerified())) {
            throw new InvalidOtpException(
                    "Email belum diverifikasi OTP: " + request.email());
        }

        User user = User.builder()
                .phoneNumber(request.phoneNumber())
                .name(request.name())
                .email(request.email())
                .role(request.role())
                .avatarUrl(request.avatarUrl())
                .isActive(true)
                .build();

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        return UserResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    @Override
    public UserResponse update(UUID id, UserUpdateRequest request) {
        User user = findEntity(id);

        if (request.name() != null) user.setName(request.name());
        if (request.email() != null) user.setEmail(request.email());
        if (request.role() != null) user.setRole(request.role());
        if (request.avatarUrl() != null) user.setAvatarUrl(request.avatarUrl());
        if (request.isActive() != null) user.setIsActive(request.isActive());

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User tidak ditemukan: " + id);
        }
        userRepository.deleteById(id);
    }

    private User findEntity(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan: " + id));
    }
}
