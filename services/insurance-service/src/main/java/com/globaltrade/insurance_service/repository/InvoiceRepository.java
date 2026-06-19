package com.globaltrade.insurance_service.repository;

import com.globaltrade.insurance_service.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository READ-ONLY untuk Invoice — digunakan insurance-service hanya untuk
 * membaca Status_Lelang invoice sebelum menerima pengajuan klaim (gateway BPMN Proses 3.0).
 *
 * Tidak ada operasi INSERT/UPDATE dari service ini.
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, String> {
}
