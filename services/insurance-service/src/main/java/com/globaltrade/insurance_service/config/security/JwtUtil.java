package com.globaltrade.insurance_service.config.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

/**
 * Implementasi JWT murni menggunakan Java Standard Library (HMAC-SHA256).
 * Tidak membutuhkan dependency JJWT eksternal.
 *
 * Format token: Base64Url(header).Base64Url(payload).Base64Url(signature)
 */
@Component
public class JwtUtil {

    @Value("${spring.security.jwt.secret}")
    private String secret;

    @Value("${spring.security.jwt.expiration}")
    private long expirationMs;

    private static final String ALGORITHM = "HmacSHA256";
    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    // -------------------------------------------------------------------------
    // Generate token
    // -------------------------------------------------------------------------

    /**
     * Membuat JWT token untuk username yang diberikan.
     *
     * @param username subjek token
     * @return JWT string
     */
    public String generateToken(String username) {
        long now = Instant.now().toEpochMilli();
        long exp = now + expirationMs;

        String headerEncoded = encodeBase64Url(HEADER);
        String payloadJson = buildPayload(username, now, exp);
        String payloadEncoded = encodeBase64Url(payloadJson);

        String signingInput = headerEncoded + "." + payloadEncoded;
        String signature = sign(signingInput);

        return signingInput + "." + signature;
    }

    // -------------------------------------------------------------------------
    // Validate token
    // -------------------------------------------------------------------------

    /**
     * Memvalidasi token: cek signature dan expiration.
     *
     * @param token JWT string
     * @return true jika valid
     */
    public boolean validateToken(String token) {
        try {
            String[] parts = splitToken(token);
            if (parts == null)
                return false;

            // Verifikasi signature
            String signingInput = parts[0] + "." + parts[1];
            String expectedSignature = sign(signingInput);
            if (!constantTimeEquals(expectedSignature, parts[2])) {
                return false;
            }

            // Verifikasi expiration
            String payloadJson = decodeBase64Url(parts[1]);
            long exp = extractField(payloadJson, "exp");
            return Instant.now().toEpochMilli() < exp;

        } catch (Exception e) {
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Extract username
    // -------------------------------------------------------------------------

    /**
     * Mengambil username (sub) dari token tanpa memvalidasi signature.
     *
     * @param token JWT string
     * @return username atau null jika gagal
     */
    public String extractUsername(String token) {
        try {
            String[] parts = splitToken(token);
            if (parts == null)
                return null;
            String payloadJson = decodeBase64Url(parts[1]);
            return extractStringField(payloadJson, "sub");
        } catch (Exception e) {
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private String buildPayload(String username, long iat, long exp) {
        return String.format(
                "{\"sub\":\"%s\",\"iat\":%d,\"exp\":%d}",
                username, iat / 1000, exp / 1000);
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8), ALGORITHM));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Gagal membuat JWT signature", e);
        }
    }

    private String encodeBase64Url(String input) {
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }

    private String decodeBase64Url(String encoded) {
        byte[] decoded = Base64.getUrlDecoder().decode(encoded);
        return new String(decoded, StandardCharsets.UTF_8);
    }

    private String[] splitToken(String token) {
        if (token == null)
            return null;
        String[] parts = token.split("\\.");
        return (parts.length == 3) ? parts : null;
    }

    /** Ekstrak field numerik dari JSON sederhana. */
    private long extractField(String json, String field) {
        String key = "\"" + field + "\":";
        int idx = json.indexOf(key);
        if (idx == -1)
            throw new IllegalArgumentException("Field tidak ditemukan: " + field);
        int start = idx + key.length();
        int end = json.indexOf(',', start);
        if (end == -1)
            end = json.indexOf('}', start);
        return Long.parseLong(json.substring(start, end).trim()) * 1000L;
    }

    /** Ekstrak field string dari JSON sederhana. */
    private String extractStringField(String json, String field) {
        String key = "\"" + field + "\":\"";
        int idx = json.indexOf(key);
        if (idx == -1)
            return null;
        int start = idx + key.length();
        int end = json.indexOf('"', start);
        return json.substring(start, end);
    }

    /** Perbandingan constant-time untuk mencegah timing attack. */
    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length())
            return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
