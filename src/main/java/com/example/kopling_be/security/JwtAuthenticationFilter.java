package com.example.kopling_be.security;

import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.InvalidTokenException;
import com.example.kopling_be.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Cek header "Authorization: Bearer <access token JWT>" di setiap request.
 * Kalau ada dan valid, isi SecurityContext supaya request dianggap
 * authenticated dengan authority ROLE_<role> (role diambil dari claim JWT,
 * BUKAN query ulang ke DB -- lihat catatan performa di JwtService).
 *
 * Tahap 8: setelah signature+expiry JWT tervalidasi, kita TETAP query
 * UserRepository sekali untuk cek User.isActive. Ini sengaja menambah 1 query
 * DB per request authenticated -- trade-off yang disadari, karena access
 * token sendiri stateless (tidak bisa "dicabut" walau user baru saja
 * dinonaktifkan admin selagi token itu belum expired). Tanpa cek ini, user
 * yang di-nonaktifkan tetap bisa pakai API sampai access token lamanya
 * expired sendiri (maks. jwt.access-token-expiration-minutes, default 30
 * menit) -- dengan cek ini, begitu isActive=false, request berikutnya
 * langsung ditolak walau access token-nya sendiri masih valid secara JWT.
 *
 * Kalau header tidak ada / token tidak valid / user tidak ditemukan / user
 * nonaktif, filter ini TIDAK menolak request langsung -- dia cuma membiarkan
 * SecurityContext kosong, lalu authorizeHttpRequests() di SecurityConfig yang
 * memutuskan apakah endpoint tsb butuh auth atau tidak (permitAll vs
 * authenticated). Kalau butuh auth dan kosong, RestAuthenticationEntryPoint
 * yang akan balikin 401.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String HEADER_NAME = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HEADER_NAME);

        if (header != null && header.startsWith(BEARER_PREFIX)) {
            String token = header.substring(BEARER_PREFIX.length());
            try {
                AccessTokenClaims claims = jwtService.parseAndValidate(token);

                User user = userRepository.findById(claims.userId())
                        .orElseThrow(() -> new InvalidTokenException(
                                "User pemilik token ini sudah tidak ada"));

                if (!Boolean.TRUE.equals(user.getIsActive())) {
                    throw new InvalidTokenException("Akun ini sudah dinonaktifkan");
                }

                List<SimpleGrantedAuthority> authorities =
                        List.of(new SimpleGrantedAuthority("ROLE_" + claims.role().name()));

                var authentication = new UsernamePasswordAuthenticationToken(
                        claims.userId(), null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (InvalidTokenException ex) {
                // Jangan lempar balik ke client dari sini -- biarkan tetap
                // unauthenticated, biar authorizeHttpRequests + entry point
                // yang menangani secara konsisten (format ErrorResponse yang sama
                // dengan GlobalExceptionHandler).
                log.debug("Access token tidak valid di filter: {}", ex.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
