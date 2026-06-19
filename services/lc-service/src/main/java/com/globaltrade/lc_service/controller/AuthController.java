package com.globaltrade.lc_service.controller;

import com.globaltrade.lc_service.dto.AuthRequest;
import com.globaltrade.lc_service.dto.AuthResponse;
import com.globaltrade.lc_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller untuk autentikasi.
 *
 * Endpoint:
 *  POST /api/v1/auth/login → terima {username, password}, return {token}
 *
 * Endpoint ini dikecualikan dari JWT filter (permit all di SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Login endpoint.
     *
     * @param request body {username, password}
     * @return 200 OK dengan {token} atau 400/401 jika gagal
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
