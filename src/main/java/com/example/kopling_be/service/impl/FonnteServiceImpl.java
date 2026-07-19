package com.example.kopling_be.service.impl;

import com.example.kopling_be.service.FonnteService;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Integrasi ke Fonnte (https://docs.fonnte.com/api-send-message/) buat kirim OTP via WhatsApp.
 * - Endpoint: POST https://api.fonnte.com/send
 * - Auth: header "Authorization: TOKEN" (bukan Bearer, token langsung)
 * - Body: form-urlencoded (target, message, countryCode, dst)
 * - Response sukses: {"status": true, "detail": "...", "id": [...], "requestid": ..., "target": [...]}
 * - Response gagal:  {"status": false, "reason": "..."}
 */
/**
 * SUDAH TIDAK DIPAKAI — digantikan EmailServiceImpl (registrasi sekarang pakai email, bukan WA).
 * @Service sengaja dilepas biar Spring gak coba instantiate ini (soalnya butuh property
 * fonnte.token yang udah dihapus). File ini boleh dihapus manual kapan aja.
 */
@Slf4j
public class FonnteServiceImpl implements FonnteService {

    private static final String DEFAULT_COUNTRY_CODE = "62";

    private final RestClient restClient;
    private final String token;

    public FonnteServiceImpl(
            @Value("${fonnte.token}") String token,
            @Value("${fonnte.api-url:https://api.fonnte.com/send}") String apiUrl) {
        this.token = token;
        this.restClient = RestClient.builder().baseUrl(apiUrl).build();
    }

    @Override
    public void sendOtp(String phoneNumber, String otpCode) {
        String message = "Kode OTP Kopling kamu: " + otpCode
                + ". Berlaku 5 menit. Jangan berikan kode ini ke siapa pun.";

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("target", phoneNumber);
        body.add("message", message);
        body.add("countryCode", DEFAULT_COUNTRY_CODE);

        FonnteSendResponse response;
        try {
            response = restClient.post()
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(body)
                    .retrieve()
                    .body(FonnteSendResponse.class);
        } catch (RestClientException ex) {
            log.error("Gagal menghubungi Fonnte untuk nomor {}", phoneNumber, ex);
            throw new RuntimeException("Gagal mengirim OTP via WhatsApp, silakan coba lagi", ex);
        }

        if (response == null || !Boolean.TRUE.equals(response.status())) {
            String reason = response != null ? response.reason() : "response kosong dari Fonnte";
            log.error("Fonnte menolak pengiriman OTP ke {}: {}", phoneNumber, reason);
            throw new RuntimeException("Gagal mengirim OTP via WhatsApp: " + reason);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record FonnteSendResponse(Boolean status, String reason, String detail) {
    }
}
