package com.globaltrade.scf_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity untuk tb_invoice — Invoice yang diupload eksportir ke SCF Marketplace.
 * Sesuai DDL 09_erd_schema.md.
 */
@Entity
@Table(name = "tb_invoice")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {

    @Id
    @Column(name = "ID_Invoice", length = 20, nullable = false)
    private String idInvoice;

    @Column(name = "ID_Eksportir", length = 15, nullable = false)
    private String idEksportir;

    @Column(name = "Nama_Buyer", length = 100, nullable = false)
    private String namaBuyer;

    /**
     * Nilai_Tagihan > 0 (sesuai DDL CHECK constraint).
     */
    @Column(name = "Nilai_Tagihan", nullable = false, precision = 15, scale = 2)
    private BigDecimal nilaiTagihan;

    @Column(name = "Tgl_Jatuh_Tempo", nullable = false)
    private LocalDate tglJatuhTempo;

    /**
     * Status_Lelang: Draft | Active | Sold | Overdue.
     * Sesuai DDL: VARCHAR(10) CHECK (Status_Lelang IN (...)).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "Status_Lelang", nullable = false, length = 10)
    @Builder.Default
    private StatusLelang statusLelang = StatusLelang.Draft;

    @Column(name = "Dokumen_URL", length = 255)
    private String dokumenUrl;

    public enum StatusLelang {
        Draft, Active, Sold, Overdue
    }
}
