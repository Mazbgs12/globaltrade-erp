package com.globaltrade.scf_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Konfigurasi Kafka untuk scf-service.
 * Mendefinisikan topic INVOICE_POSTED_TOPIC yang dipublish saat invoice diposting ke marketplace.
 */
@Configuration
public class KafkaConfig {

    public static final String INVOICE_POSTED_TOPIC = "INVOICE_POSTED_TOPIC";

    @Bean
    public NewTopic invoicePostedTopic() {
        return TopicBuilder.name(INVOICE_POSTED_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
