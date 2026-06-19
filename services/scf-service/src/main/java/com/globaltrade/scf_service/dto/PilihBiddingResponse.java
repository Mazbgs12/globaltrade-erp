package com.globaltrade.scf_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO respons setelah pemenang bid dipilih (pilihBiddingOtomatis).
 * Berisi informasi pencairan dana sesuai kamus data Notifikasi_Pencairan_Dana.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PilihBiddingResponse {

    /** Nomor referensi pencairan (format: STL-YYYYMMDD-XXXX). */
    private String noReferensi;

    /** Nama bank pemenang bid. */
    private String namaBank;

    /** Dana yang cair ke eksportir = Nilai_Tagihan - (Nilai_Tagihan * Yield/100). */
    private BigDecimal nilaiCair;

    /** Yield persen pemenang. */
    private BigDecimal yieldPersen;

    /** Timestamp pencairan. */
    private LocalDateTime waktuPencairan;

    /** ID Invoice yang dilelang. */
    private String idInvoice;

    /** Pesan status. */
    private String pesan;
}
