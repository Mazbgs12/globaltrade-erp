package com.globaltrade.scf_service.controller;

import com.globaltrade.scf_service.dto.BiddingRequest;
import com.globaltrade.scf_service.dto.InvoiceUploadRequest;
import com.globaltrade.scf_service.dto.PilihBiddingResponse;
import com.globaltrade.scf_service.entity.BiddingFactoring;
import com.globaltrade.scf_service.entity.Invoice;
import com.globaltrade.scf_service.service.FactoringService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller untuk SCF Marketplace & Factoring (Proses 2.0 — DFD Level 1).
 *
 * Semua endpoint dilindungi JWT (dikonfigurasi di SecurityConfig).
 *
 * Endpoint:
 * POST /api/v1/scf/invoice → postingMarketplace
 * POST /api/v1/scf/invoice/{id}/bid → ajukanBidding
 * POST /api/v1/scf/invoice/{id}/select-winner → pilihBiddingOtomatis
 * GET /api/v1/scf/marketplace → getKatalogAktif
 * GET /api/v1/scf/disbursement/{noReferensi} → getCetakPencairan
 */
@RestController
@RequestMapping("/api/v1/scf")
@RequiredArgsConstructor
public class ScfController {

    private final FactoringService factoringService;

    // =========================================================================
    // POST /api/v1/scf/invoice
    // =========================================================================

    /**
     * Eksportir upload invoice ke SCF Marketplace.
     * Invoice akan di-set Active dan event dipublish ke Kafka.
     *
     * @param request DTO invoice yang sudah divalidasi
     * @return 201 Created dengan data invoice yang tersimpan
     */
    @PostMapping("/invoice")
    public ResponseEntity<Invoice> postingMarketplace(
            @Valid @RequestBody InvoiceUploadRequest request) {

        Invoice invoice = factoringService.postingMarketplace(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(invoice);
    }

    // =========================================================================
    // POST /api/v1/scf/invoice/{id}/bid
    // =========================================================================

    /**
     * Bank mengajukan bid untuk invoice tertentu.
     *
     * @param id      ID Invoice yang dibid
     * @param request DTO bid berisi idBank dan yieldPersen
     * @return 201 Created dengan data bid yang tersimpan
     */
    @PostMapping("/invoice/{id}/bid")
    public ResponseEntity<BiddingFactoring> ajukanBidding(
            @PathVariable String id,
            @Valid @RequestBody BiddingRequest request) {

        BiddingFactoring bid = factoringService.ajukanBidding(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(bid);
    }

    // =========================================================================
    // POST /api/v1/scf/invoice/{id}/select-winner
    // =========================================================================

    /**
     * Memilih pemenang bid secara otomatis (yield terendah).
     * Set Status_Bid = Won/Lost, Status_Lelang = Sold, insert pencairan.
     *
     * @param id ID Invoice yang dilelang
     * @return 200 OK dengan data pencairan (noReferensi, nilaiCair, dsb.)
     */
    @PostMapping("/invoice/{id}/select-winner")
    public ResponseEntity<PilihBiddingResponse> pilihBiddingOtomatis(@PathVariable String id) {
        PilihBiddingResponse response = factoringService.pilihBiddingOtomatis(id);
        return ResponseEntity.ok(response);
    }

    // =========================================================================
    // GET /api/v1/scf/marketplace
    // =========================================================================

    /**
     * Menampilkan katalog invoice Active yang tersedia untuk dilelang.
     * Menggunakan native SQL dari 12_construction.md section C no.2.
     *
     * @return 200 OK dengan list invoice aktif diurutkan nilai terbesar
     */
    @GetMapping("/marketplace")
    public ResponseEntity<List<Map<String, Object>>> getKatalogAktif() {
        return ResponseEntity.ok(factoringService.getKatalogAktif());
    }

    // =========================================================================
    // GET /api/v1/scf/disbursement/{noReferensi}
    // =========================================================================

    /**
     * Menampilkan detail pencairan dana untuk keperluan cetak / audit.
     * Menggunakan native SQL dari 12_construction.md section C no.4.
     *
     * @param noReferensi Nomor referensi pencairan (contoh: STL-20261118-A3B2)
     * @return 200 OK dengan detail pencairan
     */
    @GetMapping("/disbursement/{noReferensi}")
    public ResponseEntity<Map<String, Object>> getCetakPencairan(
            @PathVariable String noReferensi) {

        return ResponseEntity.ok(factoringService.getCetakPencairan(noReferensi));
    }

    @GetMapping("/disbursement")
    public ResponseEntity<List<Map<String, Object>>> getAllDisbursements() {
        return ResponseEntity.ok(factoringService.getAllDisbursements());
    }
}
