package com.globaltrade.insurance_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity untuk tb_klaim_asuransi — Pengajuan klaim asuransi kredit oleh eksportir.
 *
 * DDL (09_erd_schema.md):
 *   ID_Klaim     VARCHAR(20) PK
 *   ID_Invoice   VARCHAR(20) NOT NULL REFERENCES tb_invoice
 *   Alasan_Klaim VARCHAR(100) NOT NULL
 *   Kronologi    TEXT NOT NULL
 *   Bukti_URL    VARCHAR(255)
 *   Status_Klaim VARCHAR(10) NOT NULL DEFAULT 'Review'
 *                CHECK (Status_Klaim IN ('Review','Pending','Approved','Rejected'))
 *
 * Status_Klaim mengikuti alur BPMN Proses 3.0:
 *   Review → Pending (dokumen diterima) → Approved | Rejected (keputusan asuransi)
 */
@Entity
@Table(name = "tb_klaim_asuransi")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KlaimAsuransi {

    @Id
    @Column(name = "ID_Klaim", length = 20, nullable = false)
    private String idKlaim;

    /**
     * FK ke tb_invoice — harus ada dan berstatus Overdue saat klaim diajukan.
     */
    @Column(name = "ID_Invoice", length = 20, nullable = false)
    private String idInvoice;

    /**
     * Alasan klaim — maksimal 100 karakter (DDL VARCHAR(100)).
     * Contoh nilai: "Gagal Bayar", "Penipuan Dokumen", dll. (sesuai form design Input 3).
     */
    @Column(name = "Alasan_Klaim", length = 100, nullable = false)
    private String alasanKlaim;

    /**
     * Kronologi kejadian — teks panjang (DDL TEXT).
     */
    @Column(name = "Kronologi", nullable = false, columnDefinition = "TEXT")
    private String kronologi;

    /**
     * URL dokumen bukti (opsional — wajib dilampirkan di UI sebelum submit).
     */
    @Column(name = "Bukti_URL", length = 255)
    private String buktiUrl;

    /**
     * Status klaim mengikuti enum BPMN:
     *   Review (awal) → Pending → Approved | Rejected
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "Status_Klaim", length = 10, nullable = false)
    @Builder.Default
    private StatusKlaim statusKlaim = StatusKlaim.Review;

    public enum StatusKlaim {
        Review, Pending, Approved, Rejected
    }
}
