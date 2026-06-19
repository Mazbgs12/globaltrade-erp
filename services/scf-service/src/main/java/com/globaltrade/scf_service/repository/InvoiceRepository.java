package com.globaltrade.scf_service.repository;

import com.globaltrade.scf_service.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, String> {

    /**
     * Menemukan semua invoice berdasarkan status lelang.
     *
     * @param statusLelang nilai enum StatusLelang (misal: Active)
     * @return list invoice
     */
    List<Invoice> findByStatusLelang(Invoice.StatusLelang statusLelang);

    /**
     * Native query katalog aktif dari 12_construction.md section C no.2.
     * Menampilkan invoice Active dengan sisa hari jatuh tempo, diurutkan nilai terbesar.
     */
    @Query(value = """
            SELECT
                inv.ID_Invoice,
                inv.Nama_Buyer,
                inv.Nilai_Tagihan,
                CAST(inv.Tgl_Jatuh_Tempo AS DATE) - CURRENT_DATE AS Sisa_Hari_Jatuh_Tempo
            FROM tb_invoice inv
            WHERE inv.Status_Lelang = 'Active'
              AND inv.Tgl_Jatuh_Tempo > CURRENT_DATE
            ORDER BY inv.Nilai_Tagihan DESC
            """, nativeQuery = true)
    List<Object[]> findKatalogAktif();
}
