package com.example.kopling_be.controller;

import com.example.kopling_be.dto.auth.AuthRegisterRequest;
import com.example.kopling_be.dto.auth.AuthRegisterResponse;
import com.example.kopling_be.dto.auth.LogoutRequest;
import com.example.kopling_be.dto.auth.OtpRequestRequest;
import com.example.kopling_be.dto.auth.OtpRequestResponse;
import com.example.kopling_be.dto.auth.OtpVerifyRequest;
import com.example.kopling_be.dto.auth.OtpVerifyResponse;
import com.example.kopling_be.dto.auth.RefreshRequest;
import com.example.kopling_be.dto.auth.RefreshResponse;
import com.example.kopling_be.dto.auth.RegistrationStatusResponse;
import org.springframework.http.HttpStatus;
import com.example.kopling_be.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoint alur registrasi (email -> OTP -> lengkapi profil).
 * Terpisah dari OtpVerificationController/UserController yang tetap jadi CRUD admin biasa.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    @PostMapping("/otp/request")
    public ResponseEntity<OtpRequestResponse> requestOtp(@Valid @RequestBody OtpRequestRequest request) {
        return ResponseEntity.ok(authService.requestOtp(request));
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<OtpVerifyResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        return ResponseEntity.ok(authService.verifyOtp(request));
    }

    /**
     * Dipanggil ProfileSetupPage setelah OtpVerifyResponse.isNewUser == true.
     * Ini titik User benar-benar dibuat sekaligus "first login" -- response-nya
     * langsung bawa access+refresh token, sama seperti verifyOtp untuk user lama.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthRegisterResponse> register(@Valid @RequestBody AuthRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /**
     * Tukar refresh token lama dengan sesi baru. Refresh token lama otomatis
     * di-revoke (rotasi) -- kalau ada yang coba pakai token lama itu lagi
     * setelahnya, semua sesi user ini langsung di-revoke (reuse detection).
     */
    @PostMapping("/refresh")
    public ResponseEntity<RefreshResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    /**
     * Logout satu sesi (device ini saja). Publik seperti /refresh -- validitas
     * ditentukan oleh refresh token itu sendiri, bukan access token/JWT filter,
     * karena access token bisa saja sudah expired duluan saat user logout.
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }

    /**
     * Dipanggil setiap kali app dibuka/di-resume di tengah alur registrasi, sebelum
     * nampilin layar apa pun (asal masih nyimpen email-nya di local storage/state).
     */
    @GetMapping("/registration-status")
    public ResponseEntity<RegistrationStatusResponse> getRegistrationStatus(
            @RequestParam @NotBlank @Email String email) {
        return ResponseEntity.ok(authService.getRegistrationStatus(email));
    }
}
