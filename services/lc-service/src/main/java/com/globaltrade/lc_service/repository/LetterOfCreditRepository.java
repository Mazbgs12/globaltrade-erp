package com.globaltrade.lc_service.repository;

import com.globaltrade.lc_service.entity.LetterOfCredit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LetterOfCreditRepository extends JpaRepository<LetterOfCredit, String> {

    /**
     * Menemukan semua LC milik importir tertentu.
     */
    List<LetterOfCredit> findByIdImportir(String idImportir);

    /**
     * Native query untuk dashboard LC per importir — sesuai 12_construction.md section C no.1.
     * Parameter importirId menggantikan nilai hardcode 'IMP-2026-0001'.
     */
    @Query(value = """
            SELECT
                lc.ID_LC,
                k.Nama_Perusahaan  AS Applicant,
                eks.Nama_Perusahaan AS Beneficiary,
                b.Nama_Bank         AS Issuing_Bank,
                lc.Nilai_LC,
                lc.Status_LC
            FROM tb_letter_of_credit lc
            JOIN tb_korporat k   ON lc.ID_Importir  = k.ID_Korporat
            JOIN tb_korporat eks ON lc.ID_Eksportir  = eks.ID_Korporat
            JOIN tb_bank b       ON lc.ID_Bank       = b.ID_Bank
            WHERE lc.ID_Importir = :importirId
            ORDER BY lc.Tgl_Jatuh_Tempo ASC
            """, nativeQuery = true)
    List<Object[]> findDashboardByImportir(@Param("importirId") String importirId);
}
