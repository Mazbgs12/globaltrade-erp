package com.globaltrade.insurance_service.exception;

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
 * Global exception handler untuk seluruh controller di insurance-service.
 *
 * Penanganan:
 *  - {@link MethodArgumentNotValidException} → 400 Bad Request (field validation)
 *  - {@link BusinessException}               → 400 Bad Request (aturan bisnis, misal: invoice belum Overdue)
 *  - {@link EntityNotFoundException}         → 404 Not Found
 *  - {@link RuntimeException}                → 500 Internal Server Error
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // -------------------------------------------------------------------------
    // 400 — Validasi @Valid
    // -------------------------------------------------------------------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(err.getField(), err.getDefaultMessage());
        }

        log.warn("Validasi request gagal: {}", fieldErrors);
        return ResponseEntity.badRequest().body(
                buildBody(HttpStatus.BAD_REQUEST.value(),
                        "Validasi gagal. Periksa kembali data yang dikirim.",
                        fieldErrors));
    }

    // -------------------------------------------------------------------------
    // 400 — Business Exception (gateway BPMN, validasi bisnis)
    // -------------------------------------------------------------------------

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(BusinessException ex) {
        log.warn("Business rule violation: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(
                buildBody(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), null));
    }

    // -------------------------------------------------------------------------
    // 404 — Entity Not Found
    // -------------------------------------------------------------------------

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(EntityNotFoundException ex) {
        log.warn("Entity tidak ditemukan: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                buildBody(HttpStatus.NOT_FOUND.value(), ex.getMessage(), null));
    }

    // -------------------------------------------------------------------------
    // 500 — Unexpected RuntimeException
    // -------------------------------------------------------------------------

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException ex) {
        log.error("Unexpected server error", ex);
        return ResponseEntity.internalServerError().body(
                buildBody(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Terjadi kegagalan server: " + ex.getMessage(), null));
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private Map<String, Object> buildBody(int status, String message, Object errors) {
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
