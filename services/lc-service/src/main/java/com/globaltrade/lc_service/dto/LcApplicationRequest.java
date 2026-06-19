package com.globaltrade.lc_service.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO untuk Form_Aplikasi_LC (08_data_dictionary.md).
 * Validasi field sesuai kamus data.
 */
@Data
public class LcApplicationRequest {

    /**
     * ID_Pemohon — FK ke tb_korporat, format IMP-YYYY-XXXXX.
     * Pesan error: "ID Importir tidak ditemukan" (ditangani di service layer).
     */
    @NotBlank(message = "ID Pemohon tidak boleh kosong")
    @Size(max = 15, message = "ID Pemohon maksimal 15 karakter")
    private String idPemohon;

    /**
     * Mata_Uang — ISO 4217, 3 huruf kapital.
     * Pesan error: "Format mata uang tidak valid"
     */
    @NotBlank(message = "Format mata uang tidak valid")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Format mata uang tidak valid")
    private String mataUang;

    /**
     * Nilai_LC — harus lebih dari 0.
     * Pesan error: "Nilai LC tidak boleh kosong/minus"
     */
    @NotNull(message = "Nilai LC tidak boleh kosong/minus")
    @Positive(message = "Nilai LC tidak boleh kosong/minus")
    private BigDecimal nilaiLC;

    /**
     * Tgl_Pengiriman — harus di masa mendatang (> CURDATE()).
     * Pesan error: "Tanggal pengiriman tidak valid"
     */
    @NotNull(message = "Tanggal pengiriman tidak valid")
    @Future(message = "Tanggal pengiriman tidak valid")
    private LocalDate tglPengiriman;

    /**
     * Tgl_Jatuh_Tempo — minimal 15 hari setelah Tgl_Pengiriman.
     * Pesan error: "Jatuh tempo harus minimal 15 hari setelah tanggal pengiriman"
     * (cross-field validation dilakukan di Entity @PrePersist dan di LcService)
     */
    @NotNull(message = "Tanggal jatuh tempo tidak boleh kosong")
    private LocalDate tglJatuhTempo;

    /**
     * Incoterms — standar ICC, 3 huruf kapital.
     * Pesan error: "Incoterms tidak dikenal"
     */
    @NotBlank(message = "Incoterms tidak dikenal")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Incoterms tidak dikenal")
    private String incoterms;

    /**
     * ID Eksportir (Beneficiary) — opsional dari request, wajib ada di sistem.
     */
    @NotBlank(message = "ID Eksportir tidak boleh kosong")
    @Size(max = 15, message = "ID Eksportir maksimal 15 karakter")
    private String idEksportir;

    /**
     * ID Bank Penerbit (Issuing Bank).
     */
    @NotBlank(message = "ID Bank tidak boleh kosong")
    @Size(max = 10, message = "ID Bank maksimal 10 karakter")
    private String idBank;
}
