package com.globaltrade.scf_service.service;

import org.hibernate.transform.Transformers;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import com.globaltrade.scf_service.dto.BiddingRequest;
import com.globaltrade.scf_service.dto.InvoiceUploadRequest;
import com.globaltrade.scf_service.dto.PilihBiddingResponse;
import com.globaltrade.scf_service.entity.BiddingFactoring;
import com.globaltrade.scf_service.entity.Invoice;
import com.globaltrade.scf_service.entity.PencairanDana;
import com.globaltrade.scf_service.exception.BusinessException;
import com.globaltrade.scf_service.repository.BiddingFactoringRepository;
import com.globaltrade.scf_service.repository.InvoiceRepository;
import com.globaltrade.scf_service.repository.PencairanDanaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service utama SCF Marketplace & Factoring.
 * Mengimplementasikan Proses 2.0 (DFD Level 1 / BPMN "Lelang Factoring di SCF
 * Marketplace").
 *
 * Method:
 * 1. postingMarketplace → upload invoice, set Active, publish
 * INVOICE_POSTED_TOPIC
 * 2. ajukanBidding → bank ajukan bid, validasi yield, insert Pending
 * 3. pilihBiddingOtomatis → loop manual pilih yield terendah, set Won/Lost,
 * insert pencairan
 * 4. getKatalogAktif → native query katalog invoice Active
 * 5. getCetakPencairan → native query detail pencairan by noReferensi
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FactoringService {

    public static final String INVOICE_POSTED_TOPIC = "INVOICE_POSTED_TOPIC";

    private final InvoiceRepository invoiceRepository;
    private final BiddingFactoringRepository biddingRepository;
    private final PencairanDanaRepository pencairanRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    // =========================================================================
    // 1. postingMarketplace — BPMN Task "Eksportir upload invoice → posting
    // marketplace"
    // =========================================================================

    /**
     * Menerima upload invoice dari eksportir, simpan dengan status 'Active',
     * dan publish event ke Kafka INVOICE_POSTED_TOPIC.
     *
     * @param request DTO dengan data invoice
     * @return Invoice entity yang sudah tersimpan
     */
    @Transactional
    public Invoice postingMarketplace(InvoiceUploadRequest request) {
        String idInvoice = generateIdInvoice();

        Invoice invoice = Invoice.builder()
                .idInvoice(idInvoice)
                .idEksportir(request.getIdEksportir())
                .namaBuyer(request.getNamaBuyer())
                .nilaiTagihan(request.getNilaiTagihan())
                .tglJatuhTempo(request.getTglJatuhTempo())
                .statusLelang(Invoice.StatusLelang.Active)
                .dokumenUrl(request.getDokumenUrl())
                .build();

        invoiceRepository.save(invoice);

        kafkaTemplate.send(INVOICE_POSTED_TOPIC, idInvoice, idInvoice);
        log.info("Invoice {} berhasil diposting ke marketplace. Event dikirim ke {}",
                idInvoice, INVOICE_POSTED_TOPIC);

        return invoice;
    }

    // =========================================================================
    // 2. ajukanBidding — Bank mengajukan bid ke invoice tertentu
    // =========================================================================

    /**
     * Bank mengajukan bid untuk invoice yang sedang Active.
     * Validasi:
     * - Invoice harus ada dan berstatus Active.
     * - yieldPersen harus antara 0.01 dan 99.99 (double-check selain
     * DTO @DecimalMin/Max).
     *
     * @param idInvoice ID invoice target
     * @param request   DTO berisi idBank dan yieldPersen
     * @return BiddingFactoring yang sudah tersimpan
     */
    @Transactional
    public BiddingFactoring ajukanBidding(String idInvoice, BiddingRequest request) {
        Invoice invoice = invoiceRepository.findById(idInvoice)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Invoice " + idInvoice + " tidak ditemukan"));

        if (invoice.getStatusLelang() != Invoice.StatusLelang.Active) {
            throw new BusinessException(
                    "Invoice " + idInvoice + " tidak sedang dalam status Active untuk dibid");
        }

        // Double-check validasi yield (sudah divalidasi di DTO, ini safety net)
        BigDecimal yield = request.getYieldPersen();
        if (yield == null
                || yield.compareTo(new BigDecimal("0.01")) < 0
                || yield.compareTo(new BigDecimal("99.99")) > 0) {
            throw new BusinessException("Yield persen harus antara 0.01 dan 99.99");
        }

        String idBidding = generateIdBidding();

        BiddingFactoring bid = BiddingFactoring.builder()
                .idBidding(idBidding)
                .idInvoice(idInvoice)
                .idBank(request.getIdBank())
                .yieldPersen(yield)
                .waktuBid(LocalDateTime.now())
                .statusBid(BiddingFactoring.StatusBid.Pending)
                .build();

        biddingRepository.save(bid);
        log.info("Bid {} dari Bank {} untuk Invoice {} berhasil diajukan (yield: {}%)",
                idBidding, request.getIdBank(), idInvoice, yield);

        return bid;
    }

    // =========================================================================
    // 3. pilihBiddingOtomatis — Sesuai pseudocode 12_construction.md section B
    // =========================================================================

    /**
     * Memilih pemenang bid secara otomatis berdasarkan yield terendah.
     *
     * Algoritma (loop manual, bukan SQL ORDER BY):
     * 1. Ambil semua bid untuk invoice.
     * 2. Jika tidak ada bid → kembalikan status Gagal (invoice tetap Active atau ke
     * Draft).
     * 3. Loop manual untuk menemukan bid dengan yieldPersen terkecil.
     * 4. Set Status_Bid = 'Won' untuk pemenang, 'Lost' untuk sisanya.
     * 5. Set Status_Lelang = 'Sold'.
     * 6. Hitung Nilai_Cair = Nilai_Tagihan - (Nilai_Tagihan * Yield/100).
     * 7. Insert tb_pencairan_dana.
     *
     * @param idInvoice ID invoice yang akan dilelang
     * @return {@link PilihBiddingResponse} dengan detail pencairan
     */
    @Transactional
    public PilihBiddingResponse pilihBiddingOtomatis(String idInvoice) {
        Invoice invoice = invoiceRepository.findById(idInvoice)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Invoice " + idInvoice + " tidak ditemukan"));

        List<BiddingFactoring> bids = biddingRepository.findByIdInvoice(idInvoice);

        // Tidak ada penawaran — sesuai pseudocode: set Draft, return pesan
        if (bids.isEmpty()) {
            invoice.setStatusLelang(Invoice.StatusLelang.Draft);
            invoiceRepository.save(invoice);
            log.info("Lelang Invoice {} selesai: tidak ada penawaran.", idInvoice);
            return PilihBiddingResponse.builder()
                    .idInvoice(idInvoice)
                    .pesan("Lelang Selesai: Tidak ada penawaran.")
                    .build();
        }

        // --- Loop manual untuk menemukan yield terendah (sesuai pseudocode) ---
        BiddingFactoring bestBid = bids.get(0);
        for (BiddingFactoring bid : bids) {
            if (bid.getYieldPersen().compareTo(bestBid.getYieldPersen()) < 0) {
                bestBid = bid;
            }
        }

        // --- Update semua bid: Won/Lost ---
        List<BiddingFactoring> toUpdate = new ArrayList<>();
        for (BiddingFactoring bid : bids) {
            if (bid.getIdBidding().equals(bestBid.getIdBidding())) {
                bid.setStatusBid(BiddingFactoring.StatusBid.Won);
            } else {
                bid.setStatusBid(BiddingFactoring.StatusBid.Lost);
            }
            toUpdate.add(bid);
        }
        biddingRepository.saveAll(toUpdate);

        // --- Update status invoice ke Sold ---
        invoice.setStatusLelang(Invoice.StatusLelang.Sold);
        invoiceRepository.save(invoice);

        // --- Hitung Nilai_Cair ---
        BigDecimal nilaiTagihan = invoice.getNilaiTagihan();
        BigDecimal potongan = nilaiTagihan
                .multiply(bestBid.getYieldPersen())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal nilaiCair = nilaiTagihan.subtract(potongan);

        // --- Generate No_Referensi pencairan ---
        String noReferensi = generateNoReferensiPencairan();
        LocalDateTime waktuPencairan = LocalDateTime.now();

        PencairanDana pencairan = PencairanDana.builder()
                .noReferensi(noReferensi)
                .idBidding(bestBid.getIdBidding())
                .nilaiCair(nilaiCair)
                .waktuPencairan(waktuPencairan)
                .build();

        pencairanRepository.save(pencairan);

        log.info("Pemenang Bid: {} (Bank: {}, Yield: {}%). Nilai Cair: {}. No. Referensi: {}",
                bestBid.getIdBidding(), bestBid.getIdBank(),
                bestBid.getYieldPersen(), nilaiCair, noReferensi);

        return PilihBiddingResponse.builder()
                .noReferensi(noReferensi)
                .namaBank(bestBid.getIdBank()) // ID_Bank — nama bank dari join di query cetak
                .nilaiCair(nilaiCair)
                .yieldPersen(bestBid.getYieldPersen())
                .waktuPencairan(waktuPencairan)
                .idInvoice(idInvoice)
                .pesan("Pemenang Bid Ditentukan. Dana Segera Cair.")
                .build();
    }

    // =========================================================================
    // 4. getKatalogAktif — Native query dari 12_construction.md section C no.2
    // =========================================================================

    /**
     * Mengembalikan katalog invoice Active yang tersedia untuk dilelang.
     * Diurutkan berdasarkan nilai tagihan terbesar.
     *
     * @return List of Map dengan kolom: ID_Invoice, Nama_Buyer, Nilai_Tagihan,
     *         Sisa_Hari_Jatuh_Tempo
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getKatalogAktif() {
        List<Object[]> rows = invoiceRepository.findKatalogAktif();

        return rows.stream().map(row -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("idInvoice", row[0]);
            item.put("namaBuyer", row[1]);
            item.put("nilaiTagihan", row[2]);
            item.put("sisaHariJatuhTempo", row[3]);
            return item;
        }).toList();
    }

    // =========================================================================
    // 5. getCetakPencairan — Native query dari 12_construction.md section C no.4
    // =========================================================================

    /**
     * Mengembalikan detail pencairan untuk keperluan cetak / audit.
     * Menggunakan native query join ke korporat, bank, dan bidding.
     *
     * @param noReferensi Nomor referensi pencairan (format: STL-YYYYMMDD-XXXX)
     * @return Map dengan detail pencairan
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getCetakPencairan(String noReferensi) {
        List<Object[]> rows = pencairanRepository.findCetakPencairanByNoReferensi(noReferensi);

        if (rows.isEmpty()) {
            throw new EntityNotFoundException(
                    "Data pencairan dengan No. Referensi " + noReferensi + " tidak ditemukan");
        }

        Object[] row = rows.get(0);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("noReferensi", row[0]);
        result.put("idInvoice", row[1]);
        result.put("eksportir", row[2]);
        result.put("bankPendana", row[3]);
        result.put("nilaiAwal", row[4]);
        result.put("potonganPersen", row[5]);
        result.put("danaDiterima", row[6]);
        result.put("waktuPencairan", row[7]);
        return result;
    }

    // =========================================================================
    // 6. getAllDisbursements — Ambil SEMUA data pencairan (untuk riwayat)
    // =========================================================================

    /**
     * Mengembalikan semua data pencairan dana yang pernah terjadi.
     * Digunakan untuk halaman Riwayat Pencairan di frontend.
     *
     * @return List of Map dengan kolom: noReferensi, idInvoice, namaBank,
     *         nilaiCair, waktuPencairan
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllDisbursements() {
        String sql = """
                    SELECT
                        pd.No_Referensi AS noReferensi,
                        inv.ID_Invoice AS idInvoice,
                        bk.Nama_Bank AS namaBank,
                        pd.Nilai_Cair AS nilaiCair,
                        pd.Waktu_Pencairan AS waktuPencairan
                    FROM tb_pencairan_dana pd
                    JOIN tb_bidding_factoring bf ON pd.ID_Bidding = bf.ID_Bidding
                    JOIN tb_invoice inv ON bf.ID_Invoice = inv.ID_Invoice
                    JOIN tb_bank bk ON bf.ID_Bank = bk.ID_Bank
                    ORDER BY pd.Waktu_Pencairan DESC
                """;

        return entityManager.createNativeQuery(sql)
                .unwrap(org.hibernate.query.NativeQuery.class)
                .setResultTransformer(org.hibernate.transform.Transformers.ALIAS_TO_ENTITY_MAP)
                .getResultList();
    }

    // =========================================================================
    // ID Generators
    // =========================================================================

    private String generateIdInvoice() {
        String year = String.valueOf(LocalDateTime.now().getYear());
        String unique = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "INV-" + year + "-" + unique;
    }

    private String generateIdBidding() {
        String year = String.valueOf(LocalDateTime.now().getYear());
        String unique = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "BID-" + year + "-" + unique;
    }

    private String generateNoReferensiPencairan() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String unique = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        return "STL-" + date + "-" + unique;
    }
}
