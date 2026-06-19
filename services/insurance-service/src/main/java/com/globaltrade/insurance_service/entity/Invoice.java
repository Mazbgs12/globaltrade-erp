package com.globaltrade.insurance_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tb_invoice")
@Data
public class Invoice {
    @Id
    @Column(name = "id_invoice", length = 20)
    private String idInvoice;

    @Column(name = "id_eksportir", length = 15, nullable = false)
    private String idEksportir;

    @Column(name = "nama_buyer", length = 100, nullable = false)
    private String namaBuyer;

    @Column(name = "nilai_tagihan", precision = 15, scale = 2, nullable = false)
    private BigDecimal nilaiTagihan;

    @Column(name = "tgl_jatuh_tempo", nullable = false)
    private LocalDate tglJatuhTempo;

    @Column(name = "status_lelang", length = 10, nullable = false)
    private String statusLelang;

    @Column(name = "dokumen_url", length = 255)
    private String dokumenUrl;
}