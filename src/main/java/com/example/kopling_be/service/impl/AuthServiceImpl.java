package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.auth.*;
import com.example.kopling_be.dto.otp.OtpVerificationCreateRequest;
import com.example.kopling_be.dto.otp.OtpVerificationResponse;
import com.example.kopling_be.dto.otp.OtpVerificationUpdateRequest;
import com.example.kopling_be.dto.user.UserResponse;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.DuplicateResourceException;
import com.example.kopling_be.exception.InvalidOtpException;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.UserRepository;
import com.example.kopling_be.security.IssuedTokens;
import com.example.kopling_be.service.AuthService;
import com.example.kopling_be.service.EmailService;
import com.example.kopling_be.service.OtpVerificationService;
import com.example.kopling_be.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final long OTP_EXPIRY_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;
    private static final int OTP_LENGTH = 6;

    private final OtpVerificationService otpVerificationService;
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    @Transactional
    public OtpRequestResponse requestOtp(OtpRequestRequest request) {
        String email = request.email();

        // Sengaja TIDAK menolak email yang sudah terdaftar: OTP di sini dipakai
        // ganda untuk alur daftar (user baru) maupun alur masuk (user lama,
        // termasuk reinstall app). Pembedaan baru dan lama user ditentukan di
        // verifyOtp(), bukan di sini.
        String otpCode = generateOtpCode();
        OffsetDateTime expiresAt = OffsetDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES);

        otpVerificationService.create(new OtpVerificationCreateRequest(
                email, passwordEncoder.encode(otpCode), expiresAt));

        // Kalau pengiriman email gagal, exception dilempar ke atas (mapped ke 500 oleh GlobalExceptionHandler).
        // Record OTP tetap tersimpan; kalau client retry request-otp, akan dibuatkan record baru
        // dan getLatestByEmail akan selalu ambil yang paling baru.
        emailService.sendOtp(email, otpCode);

        return new OtpRequestResponse(email, expiresAt,
                "Kode OTP telah dikirim ke email " + email);
    }

    @Override
    @Transactional
    public OtpVerifyResponse verifyOtp(OtpVerifyRequest request) {
        String email = request.email();
        OtpVerificationResponse otp = getLatestOtpOrThrow(email);

        // Idempotent: kalau kode ini sudah pernah sukses diverifikasi (mis. client retry
        // karena response sebelumnya gak nyampe akibat koneksi putus), tetap balikin sukses.
        if (Boolean.TRUE.equals(otp.isVerified())) {
            return buildVerifyResponse(email, "OTP sudah terverifikasi sebelumnya",
                    request.deviceId(), request.deviceInfo());
        }

        if (otp.expiresAt().isBefore(OffsetDateTime.now())) {
            throw new InvalidOtpException("Kode OTP sudah kadaluarsa, silakan minta kode baru");
        }

        short attempts = otp.attemptCount() != null ? otp.attemptCount() : 0;
        if (attempts >= MAX_ATTEMPTS) {
            throw new InvalidOtpException("Terlalu banyak percobaan, silakan minta kode OTP baru");
        }

        if (!passwordEncoder.matches(request.otpCode(), otp.otpCodeHash())) {
            otpVerificationService.incrementAttempt(otp.id());
            throw new InvalidOtpException("Kode OTP salah");
        }

        otpVerificationService.update(otp.id(),
                new OtpVerificationUpdateRequest(null, null, true, null));

        return buildVerifyResponse(email, "OTP berhasil diverifikasi",
                request.deviceId(), request.deviceInfo());
    }

    /**
     * Titik cabang inti: email ini sudah punya User atau belum?
     *  - Sudah -> ini efektif proses LOGIN. Terbitkan sesi (access+refresh
     *    token) langsung, sama seperti user baru yang baru selesai register().
     *  - Belum -> murni konfirmasi OTP, belum ada apa-apa buat login karena
     *    User-nya sendiri belum ada. FE lanjut ke ProfileSetupPage.
     */
    private OtpVerifyResponse buildVerifyResponse(String email, String message,
                                                    String deviceId, String deviceInfo) {
        return userRepository.findByEmail(email)
                .map(user -> {
                    IssuedTokens tokens = refreshTokenService.issue(user, deviceId, deviceInfo);
                    return new OtpVerifyResponse(email, true, message, false,
                            UserResponse.from(user), tokens.accessToken(), tokens.refreshToken());
                })
                .orElseGet(() -> new OtpVerifyResponse(email, true, message, true,
                        null, null, null));
    }

    @Override
    @Transactional
    public AuthRegisterResponse register(AuthRegisterRequest request) {
        String email = request.email();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email sudah terdaftar: " + email);
        }

        OtpVerificationResponse otp;
        try {
            otp = otpVerificationService.getLatestByEmail(email);
        } catch (ResourceNotFoundException ex) {
            throw new InvalidOtpException("Email belum diverifikasi OTP: " + email);
        }

        if (!Boolean.TRUE.equals(otp.isVerified())) {
            throw new InvalidOtpException("Email belum diverifikasi OTP: " + email);
        }

        User user = User.builder()
                .phoneNumber(request.phoneNumber())
                .name(request.name())
                .email(email)
                .role(request.role())
                .avatarUrl(request.avatarUrl())
                .isActive(true)
                .build();
        user = userRepository.save(user);

        IssuedTokens tokens = refreshTokenService.issue(user, request.deviceId(), request.deviceInfo());
        return new AuthRegisterResponse(UserResponse.from(user), tokens.accessToken(), tokens.refreshToken());
    }

    @Override
    @Transactional
    public RefreshResponse refresh(RefreshRequest request) {
        IssuedTokens tokens = refreshTokenService.rotate(
                request.refreshToken(), request.deviceId(), request.deviceInfo());
        return new RefreshResponse(tokens.accessToken(), tokens.refreshToken());
    }

    @Override
    @Transactional
    public void logout(LogoutRequest request) {
        refreshTokenService.revoke(request.refreshToken());
    }

    @Override
    @Transactional(readOnly = true)
    public RegistrationStatusResponse getRegistrationStatus(String email) {
        if (userRepository.existsByEmail(email)) {
            return new RegistrationStatusResponse(email, RegistrationStatus.ALREADY_REGISTERED, null, null);
        }

        OtpVerificationResponse otp;
        try {
            otp = otpVerificationService.getLatestByEmail(email);
        } catch (ResourceNotFoundException ex) {
            return new RegistrationStatusResponse(email, RegistrationStatus.NO_OTP, null, null);
        }

        if (Boolean.TRUE.equals(otp.isVerified())) {
            return new RegistrationStatusResponse(email, RegistrationStatus.VERIFIED_PENDING_PROFILE, null, null);
        }

        if (otp.expiresAt().isBefore(OffsetDateTime.now())) {
            // Belum diverifikasi & sudah expired -> dianggap gak ada OTP aktif, harus mulai ulang.
            return new RegistrationStatusResponse(email, RegistrationStatus.NO_OTP, null, null);
        }

        short attempts = otp.attemptCount() != null ? otp.attemptCount() : 0;
        int remaining = Math.max(0, MAX_ATTEMPTS - attempts);
        return new RegistrationStatusResponse(email, RegistrationStatus.OTP_SENT, otp.expiresAt(), remaining);
    }

    private OtpVerificationResponse getLatestOtpOrThrow(String email) {
        try {
            return otpVerificationService.getLatestByEmail(email);
        } catch (ResourceNotFoundException ex) {
            throw new InvalidOtpException("Belum pernah request OTP untuk email: " + email);
        }
    }

    private String generateOtpCode() {
        int bound = (int) Math.pow(10, OTP_LENGTH);
        int code = secureRandom.nextInt(bound);
        return String.format("%0" + OTP_LENGTH + "d", code);
    }
}
