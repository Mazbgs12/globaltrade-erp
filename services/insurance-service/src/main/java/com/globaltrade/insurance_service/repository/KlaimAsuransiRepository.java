package com.globaltrade.insurance_service.repository;

import com.globaltrade.insurance_service.entity.KlaimAsuransi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KlaimAsuransiRepository extends JpaRepository<KlaimAsuransi, String> {

    /**
     * Mencari semua klaim berdasarkan status.
     * Digunakan oleh InsuranceService.getKlaimByStatus().
     *
     * @param statusKlaim enum StatusKlaim (Review, Pending, Approved, Rejected)
     * @return list klaim dengan status tersebut
     */
    List<KlaimAsuransi> findByStatusKlaim(KlaimAsuransi.StatusKlaim statusKlaim);
}
