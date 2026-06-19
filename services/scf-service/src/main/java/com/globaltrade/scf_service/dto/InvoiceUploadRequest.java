package com.globaltrade.scf_service.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO untuk upload invoice ke SCF Marketplace (Proses 2.0 — BPMN "Eksportir upload invoice").
 * Validasi sesuai kamus data D3_Data_Invoice (08_data_dictionary.md).
 */
@Data
public class InvoiceUploadRequest {

    /**
     * ID Eksportir — FK ke tb_korporat.
     * Format: EXP-YYYY-XXXXX
     */
    @NotBlank(message = "Eksportir tidak valid")
    @Size(max = 15, message = "ID Eksportir maksimal 15 karakter")
    private String idEksportir;

    /**
     * Nama pembeli (buyer) — teks bebas.
     * Pesan error: "Nama Buyer wajib diisi"
     */
    @NotBlank(message = "Nama Buyer wajib diisi")
    @Size(max = 100, message = "Nama Buyer maksimal 100 karakter")
    private String namaBuyer;

    /**
     * Nilai tagihan invoice, harus > 0.
     * Pesan error: "Nilai tagihan tidak valid"
     */
    @NotNull(message = "Nilai tagihan tidak valid")
    @Positive(message = "Nilai tagihan tidak valid")
    private BigDecimal nilaiTagihan;

    /**
     * Tanggal jatuh tempo — harus di masa mendatang.
     */
    @NotNull(message = "Tanggal jatuh tempo tidak boleh kosong")
    @Future(message = "Tanggal jatuh tempo harus di masa mendatang")
    private LocalDate tglJatuhTempo;

    /**
     * URL dokumen invoice (opsional — bisa diisi dari proses OCR).
     */
    private String dokumenUrl;
}
