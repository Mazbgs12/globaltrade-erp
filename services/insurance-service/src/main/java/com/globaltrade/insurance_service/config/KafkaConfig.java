package com.globaltrade.insurance_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Konfigurasi Kafka untuk insurance-service.
 * Mendefinisikan topic yang dipublish oleh service ini.
 */
@Configuration
public class KafkaConfig {

    /** Dipublish saat klaim baru berhasil diajukan (status: Review). */
    public static final String CLAIM_SUBMITTED_TOPIC = "CLAIM_SUBMITTED_TOPIC";

    /** Dipublish saat klaim disetujui (status: Approved) — untuk notifikasi pencairan. */
    public static final String CLAIM_APPROVED_TOPIC  = "CLAIM_APPROVED_TOPIC";

    @Bean
    public NewTopic claimSubmittedTopic() {
        return TopicBuilder.name(CLAIM_SUBMITTED_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic claimApprovedTopic() {
        return TopicBuilder.name(CLAIM_APPROVED_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
