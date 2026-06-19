package com.globaltrade.scf_service.repository;

import com.globaltrade.scf_service.entity.PencairanDana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PencairanDanaRepository extends JpaRepository<PencairanDana, String> {

    /**
     * Native query untuk Cetak Pencairan (12_construction.md section C no.4).
     * Mengambil detail pencairan lengkap termasuk join ke invoice, korporat, dan bank.
     */
    @Query(value = """
            SELECT
                pd.No_Referensi,
                inv.ID_Invoice,
                k.Nama_Perusahaan   AS Eksportir,
                bk.Nama_Bank        AS Bank_Pendana,
                inv.Nilai_Tagihan   AS Nilai_Awal,
                bf.Yield_Persen     AS Potongan_Persen,
                pd.Nilai_Cair       AS Dana_Diterima,
                pd.Waktu_Pencairan
            FROM tb_pencairan_dana pd
            JOIN tb_bidding_factoring bf ON pd.ID_Bidding  = bf.ID_Bidding
            JOIN tb_invoice inv           ON bf.ID_Invoice  = inv.ID_Invoice
            JOIN tb_korporat k            ON inv.ID_Eksportir = k.ID_Korporat
            JOIN tb_bank bk               ON bf.ID_Bank     = bk.ID_Bank
            WHERE pd.No_Referensi = :noReferensi
            """, nativeQuery = true)
    List<Object[]> findCetakPencairanByNoReferensi(@Param("noReferensi") String noReferensi);
}
