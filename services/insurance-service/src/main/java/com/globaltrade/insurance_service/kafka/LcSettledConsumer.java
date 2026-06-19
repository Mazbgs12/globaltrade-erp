package com.globaltrade.insurance_service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka Consumer — mendengarkan event dari lc-service.
 *
 * Topik: "LC_SETTLED_TOPIC"
 * Trigger: saat lc-service berhasil menyelesaikan (settle) Letter of Credit.
 *
 * Tujuan: audit trail — mencatat bahwa LC telah selesai, yang dapat menjadi
 * pemicu verifikasi bahwa pembayaran telah dilakukan (mengurangi risiko klaim).
 */
@Component
@Slf4j
public class LcSettledConsumer {

    /**
     * Mendengarkan event LC_SETTLED_TOPIC dari lc-service.
     *
     * @param idLC payload berisi ID_LC yang sudah settled
     */
    @KafkaListener(
            topics  = "LC_SETTLED_TOPIC",
            groupId = "insurance-service-group"
    )
    public void onLcSettled(String idLC) {
        log.info("[AUDIT] LC {} telah diselesaikan (Settled). " +
                 "Insurance-service mencatat event untuk keperluan audit dan verifikasi risiko.",
                idLC);

        // TODO: Tambahkan logika jika diperlukan:
        // - Update status risiko eksportir terkait
        // - Verifikasi apakah ada klaim aktif untuk invoice yang terkait LC ini
    }
}
