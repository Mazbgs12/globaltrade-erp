package com.globaltrade.lc_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tb_korporat")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Korporat {

    @Id
    @Column(name = "ID_Korporat", length = 15, nullable = false)
    private String idKorporat;

    @Column(name = "Nama_Perusahaan", length = 100, nullable = false)
    private String namaPerusahaan;

    @Enumerated(EnumType.STRING)
    @Column(name = "Tipe_Korporat", nullable = false)
    private TipeKorporat tipeKorporat;

    @Column(name = "Alamat", length = 255, nullable = false)
    private String alamat;

    public enum TipeKorporat {
        Eksportir, Importir
    }
}
