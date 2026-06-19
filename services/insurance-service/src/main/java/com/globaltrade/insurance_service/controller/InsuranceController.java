package com.globaltrade.insurance_service.controller;

import com.globaltrade.insurance_service.dto.KlaimRequest;
import com.globaltrade.insurance_service.dto.KlaimStatusResponse;
import com.globaltrade.insurance_service.dto.StatusUpdateRequest;
import com.globaltrade.insurance_service.entity.KlaimAsuransi;
import com.globaltrade.insurance_service.service.InsuranceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller untuk Manajemen Asuransi Kredit & ECA (Proses 3.0 — DFD Level 1).
 *
 * Semua endpoint dilindungi JWT (dikonfigurasi di SecurityConfig).
 *
 * Endpoint:
 * POST /api/v1/insurance/claim → ajukanKlaim (BPMN gateway: invoice must be
 * Overdue)
 * PUT /api/v1/insurance/claim/{id}/status → updateStatusKlaim (internal)
 * GET /api/v1/insurance/claim?status=Review → getKlaimByStatus
 * GET /api/v1/insurance/claim/{id} → getDetailKlaim
 * POST /api/v1/insurance/claim/{id}/decision → simulasi webhook callback
 * ECA/Asuransi
 */
@RestController
@RequestMapping("/api/v1/insurance")
@RequiredArgsConstructor
public class InsuranceController {

    private final InsuranceService insuranceService;

    // =========================================================================
    // POST /api/v1/insurance/claim
    // =========================================================================

    /**
     * Eksportir mengajukan klaim asuransi kredit.
     * BPMN Gateway: Invoice WAJIB berstatus 'Overdue'.
     *
     * @param request DTO klaim yang divalidasi
     * @return 201 Created dengan KlaimStatusResponse
     */
    @PostMapping("/claim")
    public ResponseEntity<KlaimStatusResponse> ajukanKlaim(
            @Valid @RequestBody KlaimRequest request) {

        KlaimStatusResponse response = insuranceService.ajukanKlaim(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // =========================================================================
    // PUT /api/v1/insurance/claim/{id}/status
    // =========================================================================

    /**
     * Update status klaim secara internal (misal: staff asuransi / admin).
     * Body: { "status": "Pending" | "Approved" | "Rejected" | "Review" }
     *
     * @param id      ID klaim yang akan diupdate
     * @param request body berisi status baru
     * @return 200 OK dengan KlaimStatusResponse
     */
    @PutMapping("/claim/{id}/status")
    public ResponseEntity<KlaimStatusResponse> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody StatusUpdateRequest request) {

        KlaimStatusResponse response = insuranceService.updateStatusKlaim(id, request.getStatus());
        return ResponseEntity.ok(response);
    }

    // =========================================================================
    // GET /api/v1/insurance/claim?status=Review
    // =========================================================================

    /**
     * Mengambil semua klaim berdasarkan status.
     * Contoh: GET /api/v1/insurance/claim?status=Review
     *
     * @param status filter status klaim
     * @return 200 OK dengan list KlaimAsuransi
     */
    @GetMapping("/claim")
    public ResponseEntity<?> getKlaim(
            @RequestParam(required = false) String status) {
        if (status != null && !status.isEmpty()) {
            // Jika ada parameter status, filter berdasarkan status
            return ResponseEntity.ok(insuranceService.getKlaimByStatus(status));
        } else {
            // Jika tidak ada parameter, ambil semua
            return ResponseEntity.ok(insuranceService.getAllKlaim());
        }
    }

    // =========================================================================
    // GET /api/v1/insurance/claim/{id}
    // =========================================================================

    /**
     * Mengambil detail satu klaim berdasarkan ID.
     *
     * @param id ID klaim
     * @return 200 OK dengan KlaimAsuransi
     */
    @GetMapping("/claim/{id}")
    public ResponseEntity<KlaimAsuransi> getDetailKlaim(@PathVariable String id) {
        return ResponseEntity.ok(insuranceService.getDetailKlaim(id));
    }

    @GetMapping("/invoice/{id}/status")
    public ResponseEntity<Map<String, String>> checkInvoiceStatus(@PathVariable String id) {
        return ResponseEntity.ok(insuranceService.getInvoiceStatus(id));
    }
    // =========================================================================
    // POST /api/v1/insurance/claim/{id}/decision — WEBHOOK SIMULATION
    // =========================================================================

    /**
     * Simulasi webhook callback dari Perusahaan Asuransi / ECA.
     *
     * Dalam implementasi nyata, endpoint ini akan dipanggil oleh sistem eksternal
     * asuransi
     * setelah proses underwriting selesai (BPMN: "Task (Asuransi): review &
     * putuskan klaim").
     *
     * Body: { "status": "Approved" | "Rejected", "catatan": "..." }
     *
     * @param id      ID klaim yang menerima keputusan
     * @param request body keputusan asuransi
     * @return 200 OK dengan KlaimStatusResponse
     */
    @PostMapping("/claim/{id}/decision")
    public ResponseEntity<KlaimStatusResponse> terimaKeputusan(
            @PathVariable String id,
            @Valid @RequestBody StatusUpdateRequest request) {

        // Endpoint ini mensimulasikan callback ECA eksternal — delegasi ke
        // updateStatusKlaim
        KlaimStatusResponse response = insuranceService.updateStatusKlaim(id, request.getStatus());

        String logMsg = String.format(
                "[WEBHOOK ECA] Keputusan untuk klaim %s: %s. Catatan: %s",
                id, request.getStatus(), request.getCatatan());
        // Log sudah dilakukan di service layer
        return ResponseEntity.ok(response);
    }
}
