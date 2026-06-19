package com.globaltrade.insurance_service.service;

import com.globaltrade.insurance_service.dto.KlaimRequest;
import com.globaltrade.insurance_service.dto.KlaimStatusResponse;
import com.globaltrade.insurance_service.entity.Invoice;
import com.globaltrade.insurance_service.entity.KlaimAsuransi;
import com.globaltrade.insurance_service.exception.BusinessException;
import com.globaltrade.insurance_service.repository.InvoiceRepository;
import com.globaltrade.insurance_service.repository.KlaimAsuransiRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Service utama untuk Manajemen Asuransi Kredit & ECA.
 * Mengimplementasikan Proses 3.0 (BPMN: Eksportir → System → Asuransi/ECA).
 *
 * Alur BPMN Proses 3.0 yang diimplementasikan:
 * Start → [Eksportir isi form klaim] → Validasi Dokumen → Gateway "Dokumen
 * Lengkap?"
 * → Yes: cek status invoice → Gateway "Sudah Overdue?"
 * → Yes: request underwriting (kirim event ke Kafka, simulasi ECA)
 * → No: BusinessException (klaim ditolak — belum overdue)
 * → No: ValidationException (400 dari @Valid)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InsuranceService {

        public static final String CLAIM_SUBMITTED_TOPIC = "CLAIM_SUBMITTED_TOPIC";
        public static final String CLAIM_APPROVED_TOPIC = "CLAIM_APPROVED_TOPIC";

        /** Status invoice yang wajib sebelum klaim dapat diajukan (gateway BPMN). */
        private static final String STATUS_OVERDUE = "Overdue";

        /** Status klaim valid. */
        private static final Set<String> VALID_STATUSES = Set.of(
                        "Review", "Pending", "Approved", "Rejected");

        private final KlaimAsuransiRepository klaimRepository;
        private final InvoiceRepository invoiceRepository;
        private final KafkaTemplate<String, Object> kafkaTemplate;

        // =========================================================================
        // 1. ajukanKlaim — BPMN Gateway "Cek Overdue" → insert klaim
        // =========================================================================

        /**
         * Mengajukan klaim asuransi kredit untuk invoice yang sudah Overdue.
         *
         * Gateway BPMN Proses 3.0:
         * 1. Cek invoice ada → EntityNotFoundException jika tidak ada
         * 2. Cek Status_Lelang = 'Overdue' → BusinessException jika belum
         * 3. Simpan klaim dengan Status_Klaim = 'Review'
         * 4. Publish event ke CLAIM_SUBMITTED_TOPIC (simulasi request underwriting ke
         * ECA)
         *
         * @param request DTO klaim yang sudah divalidasi
         * @return {@link KlaimStatusResponse}
         */
        @Transactional
        public KlaimStatusResponse ajukanKlaim(KlaimRequest request) {

                // --- Gateway 1: Cek keberadaan invoice ---
                Invoice invoice = invoiceRepository.findById(request.getIdInvoice())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Invoice " + request.getIdInvoice() + " tidak ditemukan"));

                // --- Gateway 2 (BPMN "Sudah Overdue?"): klaim hanya untuk invoice Overdue ---
                if (!STATUS_OVERDUE.equalsIgnoreCase(invoice.getStatusLelang())) {
                        log.warn("Pengajuan klaim ditolak: Invoice {} berstatus '{}', bukan Overdue.",
                                        request.getIdInvoice(), invoice.getStatusLelang());
                        throw new BusinessException(
                                        "Invoice belum berstatus Overdue. Klaim tidak dapat diajukan.");
                }

                // --- Simpan klaim awal dengan status Review ---
                String idKlaim = generateIdKlaim();

                KlaimAsuransi klaim = KlaimAsuransi.builder()
                                .idKlaim(idKlaim)
                                .idInvoice(request.getIdInvoice())
                                .alasanKlaim(request.getAlasanKlaim())
                                .kronologi(request.getKronologi())
                                .buktiUrl(request.getBuktiUrl())
                                .statusKlaim(KlaimAsuransi.StatusKlaim.Review)
                                .build();

                klaimRepository.save(klaim);

                // --- Publish event — simulasi request underwriting ke Asuransi/ECA ---
                kafkaTemplate.send(CLAIM_SUBMITTED_TOPIC, idKlaim, idKlaim);
                log.info("Klaim {} berhasil diajukan untuk Invoice {}. Event dikirim ke {}.",
                                idKlaim, request.getIdInvoice(), CLAIM_SUBMITTED_TOPIC);

                return KlaimStatusResponse.builder()
                                .idKlaim(idKlaim)
                                .idInvoice(request.getIdInvoice())
                                .status(KlaimAsuransi.StatusKlaim.Review)
                                .pesan("Klaim berhasil diajukan dan sedang dalam tahap review.")
                                .timestamp(LocalDateTime.now())
                                .build();
        }

        // =========================================================================
        // 2. updateStatusKlaim — Update status dari asuransi/ECA
        // =========================================================================

        /**
         * Memperbarui status klaim — dipanggil oleh internal staff atau webhook ECA.
         *
         * Jika status baru = 'Approved', publish event ke CLAIM_APPROVED_TOPIC
         * (sesuai BPMN: "Task (System): update D4, kirim notifikasi pencairan").
         *
         * @param idKlaim    ID klaim yang akan diupdate
         * @param statusBaru status baru (harus salah satu dari: Review, Pending,
         *                   Approved, Rejected)
         * @return {@link KlaimStatusResponse}
         */
        @Transactional
        public KlaimStatusResponse updateStatusKlaim(String idKlaim, String statusBaru) {

                // Validasi nilai status
                if (!VALID_STATUSES.contains(statusBaru)) {
                        throw new BusinessException(
                                        "Status tidak valid: '" + statusBaru +
                                                        "'. Harus salah satu dari: " + VALID_STATUSES);
                }

                KlaimAsuransi klaim = klaimRepository.findById(idKlaim)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Klaim dengan ID " + idKlaim + " tidak ditemukan"));

                KlaimAsuransi.StatusKlaim newStatus = KlaimAsuransi.StatusKlaim.valueOf(statusBaru);
                klaim.setStatusKlaim(newStatus);
                klaimRepository.save(klaim);

                log.info("Status klaim {} diperbarui menjadi: {}", idKlaim, statusBaru);

                // Publish event jika Approved (BPMN: "Klaim Disetujui → proses pencairan")
                if (newStatus == KlaimAsuransi.StatusKlaim.Approved) {
                        kafkaTemplate.send(CLAIM_APPROVED_TOPIC, idKlaim, idKlaim);
                        log.info("Klaim {} disetujui. Event dikirim ke {}.", idKlaim, CLAIM_APPROVED_TOPIC);
                }

                String pesan = switch (newStatus) {
                        case Review -> "Klaim dikembalikan ke tahap review.";
                        case Pending -> "Klaim sedang dalam proses underwriting oleh Asuransi/ECA.";
                        case Approved -> "Klaim disetujui. Dana segera dicairkan.";
                        case Rejected -> "Klaim ditolak oleh Asuransi/ECA.";
                };

                return KlaimStatusResponse.builder()
                                .idKlaim(idKlaim)
                                .idInvoice(klaim.getIdInvoice())
                                .status(newStatus)
                                .pesan(pesan)
                                .timestamp(LocalDateTime.now())
                                .build();
        }

        // =========================================================================
        // 3. getKlaimByStatus — Query by status
        // =========================================================================

        /**
         * Mengambil semua klaim berdasarkan status.
         *
         * @param status string status (Review, Pending, Approved, Rejected)
         * @return list {@link KlaimAsuransi}
         */
        @Transactional(readOnly = true)
        public List<KlaimAsuransi> getKlaimByStatus(String status) {
                if (!VALID_STATUSES.contains(status)) {
                        throw new BusinessException(
                                        "Status tidak valid: '" + status + "'. Harus salah satu dari: "
                                                        + VALID_STATUSES);
                }
                return klaimRepository.findByStatusKlaim(KlaimAsuransi.StatusKlaim.valueOf(status));
        }

        /**
         * Mengecek status invoice berdasarkan ID.
         * Digunakan oleh frontend untuk validasi sebelum form klaim terbuka.
         * 
         * @param idInvoice ID invoice yang dicari
         * @return Map berisi idInvoice dan status
         */
        @Transactional(readOnly = true)
        public Map<String, String> getInvoiceStatus(String idInvoice) {
                Invoice invoice = invoiceRepository.findById(idInvoice)
                                .orElseThrow(() -> new EntityNotFoundException("Invoice tidak ditemukan"));
                return Map.of(
                                "idInvoice", invoice.getIdInvoice(),
                                "status", invoice.getStatusLelang());
        }

        /**
         * Mengambil semua data klaim (tanpa filter status).
         * Digunakan untuk halaman Hasil Keputusan Klaim (tanpa filter).
         *
         * @return List semua klaim
         */
        @Transactional(readOnly = true)
        public List<KlaimAsuransi> getAllKlaim() {
                return klaimRepository.findAll();
        }
        // =========================================================================
        // 4. getDetailKlaim — findById atau 404
        // =========================================================================

        /**
         * Mengambil detail klaim berdasarkan ID.
         *
         * @param idKlaim ID klaim
         * @return {@link KlaimAsuransi}
         */
        @Transactional(readOnly = true)
        public KlaimAsuransi getDetailKlaim(String idKlaim) {
                return klaimRepository.findById(idKlaim)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Klaim dengan ID " + idKlaim + " tidak ditemukan"));
        }

        // =========================================================================
        // Helper
        // =========================================================================

        private String generateIdKlaim() {
                String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
                String unique = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
                return "KLM-" + date + "-" + unique;
        }
}
