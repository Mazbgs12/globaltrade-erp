package com.globaltrade.scf_service.repository;

import com.globaltrade.scf_service.entity.BiddingFactoring;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingFactoringRepository extends JpaRepository<BiddingFactoring, String> {

    /**
     * Mengambil semua bid untuk invoice tertentu.
     * Digunakan oleh pilihBiddingOtomatis() untuk iterasi manual (loop).
     */
    List<BiddingFactoring> findByIdInvoice(String idInvoice);
}
