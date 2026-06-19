package com.globaltrade.lc_service.exception;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global exception handler untuk seluruh controller.
 *
 * Penanganan:
 *  - {@link MethodArgumentNotValidException} → 400 Bad Request, tampilkan semua field error
 *  - {@link EntityNotFoundException}         → 404 Not Found
 *  - {@link BusinessException}               → 400 Bad Request (validasi bisnis)
 *  - {@link RuntimeException}                → 500 Internal Server Error (non-bisnis)
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // -------------------------------------------------------------------------
    // 400 — Validasi Bean (javax.validation)
    // -------------------------------------------------------------------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(err.getField(), err.getDefaultMessage());
        }

        Map<String, Object> body = buildErrorBody(
                HttpStatus.BAD_REQUEST.value(),
                "Validasi gagal. Periksa kembali data yang dikirim.",
                fieldErrors
        );

        log.warn("Validasi request gagal: {}", fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    // -------------------------------------------------------------------------
    // 400 — Validasi bisnis (custom exception)
    // -------------------------------------------------------------------------

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessException(
            BusinessException ex) {

        Map<String, Object> body = buildErrorBody(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                null
        );

        log.warn("Business rule violation: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(body);
    }

    // -------------------------------------------------------------------------
    // 404 — Entity tidak ditemukan
    // -------------------------------------------------------------------------

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleEntityNotFound(
            EntityNotFoundException ex) {

        Map<String, Object> body = buildErrorBody(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                null
        );

        log.warn("Entity tidak ditemukan: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    // -------------------------------------------------------------------------
    // 500 — RuntimeException umum (non-bisnis)
    // -------------------------------------------------------------------------

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(
            RuntimeException ex) {

        // Jika pesan mengandung kata kunci validasi bisnis, kembalikan 400
        if (ex.getMessage() != null &&
                (ex.getMessage().contains("Jatuh tempo")
                        || ex.getMessage().contains("Nilai LC")
                        || ex.getMessage().contains("jatuh tempo"))) {

            Map<String, Object> body = buildErrorBody(
                    HttpStatus.BAD_REQUEST.value(),
                    ex.getMessage(),
                    null
            );
            log.warn("Runtime business rule violation: {}", ex.getMessage());
            return ResponseEntity.badRequest().body(body);
        }

        Map<String, Object> body = buildErrorBody(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Terjadi kegagalan server: " + ex.getMessage(),
                null
        );

        log.error("Unexpected server error", ex);
        return ResponseEntity.internalServerError().body(body);
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private Map<String, Object> buildErrorBody(int status, String message, Object errors) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status);
        body.put("message", message);
        if (errors != null) {
            body.put("errors", errors);
        }
        return body;
    }
}
