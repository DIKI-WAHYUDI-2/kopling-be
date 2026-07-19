package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.otp.OtpVerificationCreateRequest;
import com.example.kopling_be.dto.otp.OtpVerificationResponse;
import com.example.kopling_be.dto.otp.OtpVerificationUpdateRequest;
import com.example.kopling_be.entity.OtpVerification;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.OtpVerificationRepository;
import com.example.kopling_be.service.OtpVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OtpVerificationServiceImpl implements OtpVerificationService {

    private static final long DEFAULT_EXPIRY_MINUTES = 5;

    private final OtpVerificationRepository otpVerificationRepository;

    @Override
    public OtpVerificationResponse create(OtpVerificationCreateRequest request) {
        OffsetDateTime expiresAt = request.expiresAt() != null
                ? request.expiresAt()
                : OffsetDateTime.now().plusMinutes(DEFAULT_EXPIRY_MINUTES);

        OtpVerification otp = OtpVerification.builder()
                .email(request.email())
                .otpCodeHash(request.otpCodeHash())
                .expiresAt(expiresAt)
                .isVerified(false)
                .attemptCount((short) 0)
                .build();

        return OtpVerificationResponse.from(otpVerificationRepository.save(otp));
    }

    @Override
    @Transactional(readOnly = true)
    public OtpVerificationResponse getById(UUID id) {
        return OtpVerificationResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OtpVerificationResponse> getAll(Pageable pageable) {
        return otpVerificationRepository.findAll(pageable).map(OtpVerificationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OtpVerificationResponse> getByEmail(String email, Pageable pageable) {
        return otpVerificationRepository.findByEmail(email, pageable)
                .map(OtpVerificationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public OtpVerificationResponse getLatestByEmail(String email) {
        return otpVerificationRepository.findTopByEmailOrderByCreatedAtDesc(email)
                .map(OtpVerificationResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Belum ada OTP verification untuk email: " + email));
    }

    @Override
    public OtpVerificationResponse update(UUID id, OtpVerificationUpdateRequest request) {
        OtpVerification otp = findEntity(id);

        if (request.otpCodeHash() != null) otp.setOtpCodeHash(request.otpCodeHash());
        if (request.expiresAt() != null) otp.setExpiresAt(request.expiresAt());
        if (request.isVerified() != null) otp.setIsVerified(request.isVerified());
        if (request.attemptCount() != null) otp.setAttemptCount(request.attemptCount());

        return OtpVerificationResponse.from(otpVerificationRepository.save(otp));
    }

    @Override
    public OtpVerificationResponse incrementAttempt(UUID id) {
        OtpVerification otp = findEntity(id);
        short current = otp.getAttemptCount() != null ? otp.getAttemptCount() : 0;
        otp.setAttemptCount((short) (current + 1));
        return OtpVerificationResponse.from(otpVerificationRepository.save(otp));
    }

    @Override
    public void delete(UUID id) {
        if (!otpVerificationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Otp verification tidak ditemukan: " + id);
        }
        otpVerificationRepository.deleteById(id);
    }

    private OtpVerification findEntity(UUID id) {
        return otpVerificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Otp verification tidak ditemukan: " + id));
    }
}
