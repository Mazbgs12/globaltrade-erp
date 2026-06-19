package com.globaltrade.lc_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_letter_of_credit")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LetterOfCredit {

    @Id
    @Column(name = "ID_LC", length = 20, nullable = false)
    private String idLC;

    @Column(name = "ID_Importir", length = 15, nullable = false)
    private String idImportir;

    @Column(name = "ID_Eksportir", length = 15, nullable = false)
    private String idEksportir;

    @Column(name = "ID_Bank", length = 10, nullable = false)
    private String idBank;

    @Column(name = "Mata_Uang", length = 3, nullable = false, columnDefinition = "CHAR(3)")
    private String mataUang;

    @Column(name = "Nilai_LC", nullable = false, precision = 15, scale = 2)
    private BigDecimal nilaiLC;

    @Column(name = "Tgl_Pengiriman", nullable = false)
    private LocalDate tglPengiriman;

    @Column(name = "Tgl_Jatuh_Tempo", nullable = false)
    private LocalDate tglJatuhTempo;

    @Column(name = "Incoterms", length = 3, nullable = false)
    private String incoterms;

    @Enumerated(EnumType.STRING)
    @Column(name = "Status_LC", nullable = false)
    @Builder.Default
    private StatusLC statusLC = StatusLC.Draft;

    @Column(name = "No_Referensi_Settlement", length = 20, unique = true)
    private String noReferensiSettlement;

    @Column(name = "Waktu_Settlement")
    private LocalDateTime waktuSettlement;

    // -------------------------------------------------------------------------
    // Enum Status_LC sesuai DDL: Draft, Proses, Settled, Ditolak, Gagal
    // -------------------------------------------------------------------------
    public enum StatusLC {
        Draft, Proses, Settled, Ditolak, Gagal
    }

    // -------------------------------------------------------------------------
    // Cross-field validation: Tgl_Jatuh_Tempo >= Tgl_Pengiriman + 15 hari
    // -------------------------------------------------------------------------
    public boolean isJatuhTempoValid() {
        if (tglJatuhTempo == null || tglPengiriman == null) {
            return false;
        }
        return !tglJatuhTempo.isBefore(tglPengiriman.plusDays(15));
    }

    @PrePersist
    @PreUpdate
    private void validateCrossField() {
        if (!isJatuhTempoValid()) {
            throw new RuntimeException(
                    "Jatuh tempo minimal 15 hari setelah pengiriman");
        }
    }

    // Convenience state-transition methods (dari class diagram 12_construction.md)
    public void setDraft() {
        this.statusLC = StatusLC.Draft;
    }

    public void setProses() {
        this.statusLC = StatusLC.Proses;
    }

    public void setSettled() {
        this.statusLC = StatusLC.Settled;
    }
}
