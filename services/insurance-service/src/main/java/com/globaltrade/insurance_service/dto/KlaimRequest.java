package com.globaltrade.insurance_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO untuk pengajuan klaim asuransi kredit — Input 3 (05_input_design.md).
 *
 * Validasi frontend (05_input_design.md): Status invoice HARUS 'Overdue'.
 * Validasi backend (BPMN gateway): dicek di InsuranceService.ajukanKlaim().
 */
@Data
public class KlaimRequest {

    /**
     * ID Invoice yang diklaim — harus ada di database dan berstatus Overdue.
     * Format: INV-YYYY-XXXXXXXX
     */
    @NotBlank(message = "ID Invoice tidak boleh kosong")
    private String idInvoice;

    /**
     * Alasan klaim — dipilih dari dropdown (05_input_design.md).
     * Maksimal 100 karakter (sesuai DDL VARCHAR(100)).
     * Contoh: "Gagal Bayar", "Penipuan Dokumen", "Force Majeure".
     */
    @NotBlank(message = "Alasan klaim tidak boleh kosong")
    @Size(max = 100, message = "Alasan klaim maksimal 100 karakter")
    private String alasanKlaim;

    /**
     * Kronologi kejadian — deskripsi lengkap, tidak ada batas karakter (TEXT di DDL).
     */
    @NotBlank(message = "Kronologi tidak boleh kosong")
    private String kronologi;

    /**
     * URL dokumen bukti (B/L, kontrak, dsb.) — opsional di DTO,
     * tetapi wajib di UI sebelum tombol submit aktif (05_input_design.md).
     */
    private String buktiUrl;
}
