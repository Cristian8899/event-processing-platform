package com.crist.platform.processingservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic ingestedTopic() {
        return new NewTopic("security.event.ingested", 1, (short) 1);
    }

    @Bean
    public NewTopic retryTopic() {
        return new NewTopic("security.event.retry", 1, (short) 1);
    }

    @Bean
    public NewTopic dlqTopic() {
        return new NewTopic("security.event.dlq", 1, (short) 1);
    }
}