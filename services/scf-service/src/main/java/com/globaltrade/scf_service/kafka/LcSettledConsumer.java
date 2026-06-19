package com.globaltrade.scf_service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka Consumer — mendengarkan event dari lc-service.
 *
 * Topik: "LC_SETTLED_TOPIC"
 * Trigger: saat lc-service berhasil menyelesaikan (settle) Letter of Credit.
 *
 * Tujuan saat ini: logging event untuk integrasi / audit trail.
 * Dapat dikembangkan untuk memicu proses lanjutan (misal: buka lelang otomatis).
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
            groupId = "scf-service-group"
    )
    public void onLcSettled(String idLC) {
        log.info("[LcSettledConsumer] LC {} telah diselesaikan (Settled). " +
                 "SCF Marketplace dapat memproses invoice terkait.", idLC);

        // TODO: tambahkan logika bisnis lanjutan di sini jika diperlukan
        // Contoh: verifikasi kelayakan eksportir, buka lelang otomatis, dsb.
    }
}
