package com.example.kopling_be.service;

import com.example.kopling_be.dto.auth.OtpRequestRequest;
import com.example.kopling_be.dto.auth.OtpRequestResponse;
import com.example.kopling_be.dto.auth.OtpVerifyRequest;
import com.example.kopling_be.dto.auth.OtpVerifyResponse;
import com.example.kopling_be.dto.auth.AuthRegisterRequest;
import com.example.kopling_be.dto.auth.AuthRegisterResponse;
import com.example.kopling_be.dto.auth.LogoutRequest;
import com.example.kopling_be.dto.auth.RegistrationStatusResponse;

public interface AuthService {
    OtpRequestResponse requestOtp(OtpRequestRequest request);
    OtpVerifyResponse verifyOtp(OtpVerifyRequest request);
    RegistrationStatusResponse getRegistrationStatus(String email);
    AuthRegisterResponse register(AuthRegisterRequest request);
    RefreshResponse refresh(RefreshRequest request);

    /**
     * Logout satu sesi (device yang lagi dipakai saat ini). Idempotent --
     * lihat catatan di RefreshTokenService.revoke().
     */
    void logout(LogoutRequest request);
}
