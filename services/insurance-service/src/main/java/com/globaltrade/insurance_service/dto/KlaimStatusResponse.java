package com.globaltrade.insurance_service.dto;

import com.globaltrade.insurance_service.entity.KlaimAsuransi;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO respons untuk operasi klaim asuransi.
 * Dikembalikan setelah ajukanKlaim(), updateStatusKlaim(), dan getDetailKlaim().
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KlaimStatusResponse {

    /** ID unik klaim (format: KLM-YYYYMMDD-XXXX). */
    private String idKlaim;

    /** ID Invoice yang diklaim. */
    private String idInvoice;

    /** Status klaim saat ini: Review | Pending | Approved | Rejected. */
    private KlaimAsuransi.StatusKlaim status;

    /** Pesan hasil operasi atau keterangan tambahan. */
    private String pesan;

    /** Timestamp operasi. */
    private LocalDateTime timestamp;
}
