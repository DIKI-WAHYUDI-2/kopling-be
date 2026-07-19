package com.example.kopling_be.security;

import com.example.kopling_be.exception.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Dipanggil Spring Security saat request ke endpoint yang butuh auth
 * (authenticated()) tapi SecurityContext kosong -- baik karena header
 * Authorization tidak ada sama sekali, atau JwtAuthenticationFilter sudah
 * menolaknya (access token tidak valid/expired). Balikin format ErrorResponse
 * yang sama dengan GlobalExceptionHandler.handleInvalidToken supaya konsisten
 * dari sudut pandang client, walau jalur kodenya beda (filter, bukan
 * exception handler @ControllerAdvice).
 */
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                          AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponse body = ErrorResponse.of(401, "Unauthorized",
                "Akses ditolak: token tidak ada atau tidak valid");
        objectMapper.writeValue(response.getWriter(), body);
    }
}
