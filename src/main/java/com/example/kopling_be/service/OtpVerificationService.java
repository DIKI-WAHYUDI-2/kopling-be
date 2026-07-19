package com.example.kopling_be.service;

import com.example.kopling_be.dto.otp.OtpVerificationCreateRequest;
import com.example.kopling_be.dto.otp.OtpVerificationResponse;
import com.example.kopling_be.dto.otp.OtpVerificationUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OtpVerificationService {
    OtpVerificationResponse create(OtpVerificationCreateRequest request);
    OtpVerificationResponse getById(UUID id);
    Page<OtpVerificationResponse> getAll(Pageable pageable);
    Page<OtpVerificationResponse> getByEmail(String email, Pageable pageable);
    OtpVerificationResponse getLatestByEmail(String email);
    OtpVerificationResponse update(UUID id, OtpVerificationUpdateRequest request);
    OtpVerificationResponse incrementAttempt(UUID id);
    void delete(UUID id);
}
