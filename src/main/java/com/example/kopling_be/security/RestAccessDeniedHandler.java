package com.example.kopling_be.security;

import com.example.kopling_be.exception.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Dipanggil kalau request SUDAH authenticated (access token valid) tapi
 * authority-nya tidak cukup buat endpoint tsb (mis. nanti dipakai untuk
 * @PreAuthorize("hasRole('ADMIN')") di UserController). Belum ada aturan
 * role-based di Tahap 7 ini, tapi handler-nya disiapkan sekalian supaya
 * formatnya konsisten begitu aturan role mulai ditambahkan.
 */
@Component
@RequiredArgsConstructor
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                        AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponse body = ErrorResponse.of(403, "Forbidden",
                "Akses ditolak: tidak punya izin untuk resource ini");
        objectMapper.writeValue(response.getWriter(), body);
    }
}
