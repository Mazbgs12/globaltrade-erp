package com.globaltrade.scf_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity untuk tb_pencairan_dana — Rekam pencairan dana ke eksportir setelah bid terpilih.
 * Nilai_Cair = Nilai_Tagihan - (Nilai_Tagihan * Yield_Persen / 100).
 */
@Entity
@Table(name = "tb_pencairan_dana")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PencairanDana {

    @Id
    @Column(name = "No_Referensi", length = 20, nullable = false)
    private String noReferensi;

    @Column(name = "ID_Bidding", length = 20, nullable = false)
    private String idBidding;

    /**
     * Nilai_Cair = Nilai_Tagihan − (Nilai_Tagihan × Yield_Persen / 100).
     */
    @Column(name = "Nilai_Cair", nullable = false, precision = 15, scale = 2)
    private BigDecimal nilaiCair;

    @Column(name = "Waktu_Pencairan", nullable = false)
    private LocalDateTime waktuPencairan;
}
