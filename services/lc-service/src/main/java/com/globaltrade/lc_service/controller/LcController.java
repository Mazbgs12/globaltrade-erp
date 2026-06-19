package com.globaltrade.lc_service.controller;

import com.globaltrade.lc_service.dto.LcApplicationRequest;
import com.globaltrade.lc_service.dto.LcApplicationResponse;
import com.globaltrade.lc_service.service.LcService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller untuk manajemen Letter of Credit (Proses 1.0 — DFD Level 1).
 *
 * Endpoint:
 *  POST /api/v1/lc/application         → Ajukan LC baru
 *  PUT  /api/v1/lc/{id}/settle         → Settlement LC
 *  GET  /api/v1/lc/dashboard?importirId → Dashboard LC per importir
 *
 * Semua endpoint membutuhkan JWT yang valid (dikonfigurasi di SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/lc")
@RequiredArgsConstructor
public class LcController {

    private final LcService lcService;

    // =========================================================================
    // POST /api/v1/lc/application
    // =========================================================================

    /**
     * Mengajukan LC baru.
     *
     * @param request DTO yang sudah divalidasi oleh @Valid
     * @return 201 Created dengan LcApplicationResponse
     */
    @PostMapping("/application")
    public ResponseEntity<LcApplicationResponse> ajukanLC(
            @Valid @RequestBody LcApplicationRequest request) {

        LcApplicationResponse response = lcService.ajukanLC(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // =========================================================================
    // PUT /api/v1/lc/{id}/settle
    // =========================================================================

    /**
     * Menyelesaikan (settle) LC berdasarkan ID.
     *
     * @param id ID_LC yang akan diselesaikan
     * @return 200 OK dengan LcApplicationResponse berisi No_Referensi_Settlement
     */
    @PutMapping("/{id}/settle")
    public ResponseEntity<LcApplicationResponse> settleLC(@PathVariable String id) {
        LcApplicationResponse response = lcService.generateDokumenSettlement(id);
        return ResponseEntity.ok(response);
    }

    // =========================================================================
    // GET /api/v1/lc/dashboard?importirId=xxx
    // =========================================================================

    /**
     * Menampilkan dashboard status LC milik importir tertentu.
     * Menggunakan native SQL query (sesuai 12_construction.md section C no.1).
     *
     * @param importirId ID importir, contoh: IMP-2026-0001
     * @return 200 OK dengan list data dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<List<Map<String, Object>>> getDashboard(
            @RequestParam String importirId) {

        List<Map<String, Object>> dashboard = lcService.getDashboardByImportir(importirId);
        return ResponseEntity.ok(dashboard);
    }
}
