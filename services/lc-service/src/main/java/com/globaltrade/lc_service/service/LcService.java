package com.globaltrade.lc_service.service;

import com.globaltrade.lc_service.config.KafkaConfig;
import com.globaltrade.lc_service.dto.LcApplicationRequest;
import com.globaltrade.lc_service.dto.LcApplicationResponse;
import com.globaltrade.lc_service.entity.LetterOfCredit;
import com.globaltrade.lc_service.exception.BusinessException;
import com.globaltrade.lc_service.repository.BankRepository;
import com.globaltrade.lc_service.repository.KorporatRepository;
import com.globaltrade.lc_service.repository.LetterOfCreditRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service layer untuk manajemen Letter of Credit (Proses 1.0 — DFD 06).
 *
 * Method utama:
 *  - {@link #ajukanLC(LcApplicationRequest)}            → Proses pengajuan LC baru
 *  - {@link #generateDokumenSettlement(String)}          → Proses settlement LC
 *  - {@link #getDashboardByImportir(String)}             → Dashboard status LC per importir
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LcService {

    private final LetterOfCreditRepository lcRepository;
    private final KorporatRepository       korporatRepository;
    private final BankRepository           bankRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // =========================================================================
    // 1. ajukanLC — Pseudocode dari 12_construction.md section B
    // =========================================================================

    /**
     * Memproses pengajuan LC baru dari importir.
     *
     * Validasi bisnis:
     *  1. nilaiLC > 0 (sudah dicek oleh @Positive di DTO, double-check di sini)
     *  2. tglJatuhTempo >= tglPengiriman + 15 hari
     *  3. ID_Pemohon (Importir) harus ada di tb_korporat
     *  4. ID_Eksportir harus ada di tb_korporat
     *  5. ID_Bank harus ada di tb_bank
     *
     * @param request DTO dari controller
     * @return {@link LcApplicationResponse} dengan ID_LC dan status
     */
    @Transactional
    public LcApplicationResponse ajukanLC(LcApplicationRequest request) {

        // --- Validasi bisnis: Nilai LC ---
        if (request.getNilaiLC() == null || request.getNilaiLC().signum() <= 0) {
            return LcApplicationResponse.builder()
                    .pesan("Nilai LC tidak valid. Harus lebih dari 0.")
                    .build();
        }

        // --- Validasi bisnis: Tgl Jatuh Tempo >= Tgl Pengiriman + 15 hari ---
        if (request.getTglJatuhTempo() == null || request.getTglPengiriman() == null
                || request.getTglJatuhTempo()
                          .isBefore(request.getTglPengiriman().plusDays(15))) {
            return LcApplicationResponse.builder()
                    .pesan("Tanggal jatuh tempo harus minimal 15 hari setelah tanggal pengiriman.")
                    .build();
        }

        // --- Validasi referensi: Importir ---
        korporatRepository.findById(request.getIdPemohon())
                .orElseThrow(() -> new BusinessException("ID Importir tidak ditemukan"));

        // --- Validasi referensi: Eksportir ---
        korporatRepository.findById(request.getIdEksportir())
                .orElseThrow(() -> new BusinessException("Eksportir tidak valid"));

        // --- Validasi referensi: Bank ---
        bankRepository.findById(request.getIdBank())
                .orElseThrow(() -> new BusinessException("ID Bank tidak ditemukan"));

        // --- Buat entitas LC ---
        String idLC = generateIdLC();

        LetterOfCredit lc = LetterOfCredit.builder()
                .idLC(idLC)
                .idImportir(request.getIdPemohon())
                .idEksportir(request.getIdEksportir())
                .idBank(request.getIdBank())
                .mataUang(request.getMataUang())
                .nilaiLC(request.getNilaiLC())
                .tglPengiriman(request.getTglPengiriman())
                .tglJatuhTempo(request.getTglJatuhTempo())
                .incoterms(request.getIncoterms())
                .statusLC(LetterOfCredit.StatusLC.Proses)
                .build();

        // @PrePersist akan memvalidasi cross-field sekali lagi
        lcRepository.save(lc);

        // --- Publish event ke Kafka ---
        kafkaTemplate.send(KafkaConfig.LC_CREATED_TOPIC, idLC, idLC);
        log.info("LC {} berhasil diajukan dan event dipublish ke {}", idLC, KafkaConfig.LC_CREATED_TOPIC);

        return LcApplicationResponse.builder()
                .idLC(idLC)
                .status(LetterOfCredit.StatusLC.Proses)
                .pesan("Aplikasi LC berhasil diajukan.")
                .build();
    }

    // =========================================================================
    // 2. generateDokumenSettlement — Pseudocode dari 12_construction.md section B
    // =========================================================================

    /**
     * Menyelesaikan LC yang sedang dalam status "Proses".
     *
     * Langkah:
     *  1. Ambil LC berdasarkan ID.
     *  2. Pastikan statusLC == "Proses".
     *  3. Generate No_Referensi_Settlement = "STL-LC-" + UUID unik.
     *  4. Update status ke "Settled", set Waktu_Settlement.
     *  5. Publish event ke LC_SETTLED_TOPIC.
     *
     * @param idLC ID unik LC
     * @return {@link LcApplicationResponse} dengan no referensi
     */
    @Transactional
    public LcApplicationResponse generateDokumenSettlement(String idLC) {

        LetterOfCredit lc = lcRepository.findById(idLC)
                .orElseThrow(() -> new EntityNotFoundException(
                        "LC dengan ID " + idLC + " tidak ditemukan"));

        if (lc.getStatusLC() != LetterOfCredit.StatusLC.Proses) {
            return LcApplicationResponse.builder()
                    .idLC(idLC)
                    .status(lc.getStatusLC())
                    .pesan("LC belum dalam status siap settlement.")
                    .build();
        }

        // Generate referensi unik
        String noReferensi = "STL-LC-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase();

        lc.setSettled();
        lc.setNoReferensiSettlement(noReferensi);
        lc.setWaktuSettlement(LocalDateTime.now());

        lcRepository.save(lc);

        // Publish event ke Kafka
        kafkaTemplate.send(KafkaConfig.LC_SETTLED_TOPIC, idLC, idLC);
        log.info("LC {} berhasil diselesaikan. Referensi: {}. Event dipublish ke {}",
                idLC, noReferensi, KafkaConfig.LC_SETTLED_TOPIC);

        return LcApplicationResponse.builder()
                .idLC(idLC)
                .status(LetterOfCredit.StatusLC.Settled)
                .pesan("LC berhasil diselesaikan. No. Referensi: " + noReferensi)
                .build();
    }

    // =========================================================================
    // 3. getDashboardByImportir — Native query dari 12_construction.md section C no.1
    // =========================================================================

    /**
     * Mengembalikan daftar LC milik importir dengan informasi join ke korporat & bank.
     * Menggunakan native query seperti yang didefinisikan di LetterOfCreditRepository.
     *
     * @param idImportir ID importir (format: IMP-YYYY-XXXXX)
     * @return List of Object[] dengan kolom: ID_LC, Applicant, Beneficiary, Issuing_Bank, Nilai_LC, Status_LC
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDashboardByImportir(String idImportir) {

        List<Object[]> rows = lcRepository.findDashboardByImportir(idImportir);

        return rows.stream().map(row -> {
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("idLC",        row[0]);
            item.put("applicant",   row[1]);
            item.put("beneficiary", row[2]);
            item.put("issuingBank", row[3]);
            item.put("nilaiLC",     row[4]);
            item.put("statusLC",    row[5]);
            return item;
        }).toList();
    }

    // =========================================================================
    // Helper
    // =========================================================================

    /**
     * Generate ID LC dengan format LC-YYYYMMDD-XXXX (unik, berbasis timestamp + random).
     */
    private String generateIdLC() {
        String date   = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String unique = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        return "LC-" + date + "-" + unique;
    }
}
