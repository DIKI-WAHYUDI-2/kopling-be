package com.example.kopling_be.config;

import com.example.kopling_be.security.JwtAuthenticationFilter;
import com.example.kopling_be.security.RestAccessDeniedHandler;
import com.example.kopling_be.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Filter chain custom -- app ini stateless (session per JWT), BUKAN pakai
 * session+cookie bawaan spring-boot-starter-security. Endpoint alur
 * registrasi/login (/api/auth/**, kecuali /logout dan /refresh yang memang
 * publik karena divalidasi sendiri oleh refresh token, bukan JWT) dibiarkan
 * publik; selain itu wajib bawa access token JWT yang valid.
 *
 * Aturan role-based per endpoint (mis. UserController dikunci ADMIN) BELUM
 * ditambahkan di sini -- itu menyusul di luar Tahap 7, biar app bisa jalan
 * dulu dengan aturan "asal login = boleh akses", lalu role-based
 * authorization ditambah bertahap per controller.
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF tidak relevan: tidak ada session/cookie, auth murni lewat
                // header Authorization per request (stateless API buat mobile app).
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/otp/request",
                                "/api/auth/otp/verify",
                                "/api/auth/register",
                                "/api/auth/refresh",
                                "/api/auth/logout",
                                "/api/auth/registration-status"
                        ).permitAll()
                        // Swagger/OpenAPI: dokumentasi API, tidak perlu login buat lihat.
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
