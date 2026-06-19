package com.globaltrade.lc_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Konfigurasi Kafka: mendefinisikan topic LC_CREATED_TOPIC dan LC_SETTLED_TOPIC.
 * Spring Kafka akan otomatis membuat topic ini jika belum ada di broker
 * (memerlukan auto.create.topics.enable=true di broker, atau Kafka AdminClient).
 */
@Configuration
public class KafkaConfig {

    public static final String LC_CREATED_TOPIC  = "LC_CREATED_TOPIC";
    public static final String LC_SETTLED_TOPIC  = "LC_SETTLED_TOPIC";

    /**
     * Topic untuk event saat LC baru berhasil diajukan.
     * 1 partition, 1 replica (dev setting).
     */
    @Bean
    public NewTopic lcCreatedTopic() {
        return TopicBuilder.name(LC_CREATED_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }

    /**
     * Topic untuk event saat LC berhasil diselesaikan (Settled).
     */
    @Bean
    public NewTopic lcSettledTopic() {
        return TopicBuilder.name(LC_SETTLED_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
