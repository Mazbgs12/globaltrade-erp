package com.globaltrade.lc_service.dto;

import com.globaltrade.lc_service.entity.LetterOfCredit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO respons untuk operasi LC (ajukan / settle).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LcApplicationResponse {

    /** Nomor identifikasi LC yang dibuat/diproses. */
    private String idLC;

    /** Status terkini LC (Draft | Proses | Settled | Ditolak | Gagal). */
    private LetterOfCredit.StatusLC status;

    /** Pesan hasil operasi (sukses atau error bisnis). */
    private String pesan;
}
