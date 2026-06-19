package com.globaltrade.lc_service.service;

import com.globaltrade.lc_service.config.security.JwtUtil;
import com.globaltrade.lc_service.dto.AuthRequest;
import com.globaltrade.lc_service.dto.AuthResponse;
import com.globaltrade.lc_service.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service autentikasi — user disimpan hardcode untuk sementara.
 * Ganti dengan UserRepository + BCrypt di production.
 *
 * Kredensial hardcode:
 *  - admin / password
 *  - user  / userpass
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final JwtUtil jwtUtil;

    /** Penyimpanan user sementara (username → password). */
    private static final Map<String, String> HARDCODED_USERS = Map.of(
            "admin", "password",
            "user",  "userpass"
    );

    /**
     * Memvalidasi kredensial dan menghasilkan JWT token.
     *
     * @param request {username, password}
     * @return {@link AuthResponse} berisi JWT token
     * @throws BusinessException jika kredensial tidak valid
     */
    public AuthResponse login(AuthRequest request) {
        String expectedPassword = HARDCODED_USERS.get(request.getUsername());

        if (expectedPassword == null || !expectedPassword.equals(request.getPassword())) {
            log.warn("Login gagal untuk username: {}", request.getUsername());
            throw new BusinessException("Username atau password salah");
        }

        String token = jwtUtil.generateToken(request.getUsername());
        log.info("Login berhasil untuk username: {}", request.getUsername());

        return new AuthResponse(token);
    }
}
