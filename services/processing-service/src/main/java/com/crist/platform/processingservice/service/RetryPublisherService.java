package com.crist.platform.processingservice.service;

import com.crist.platform.processingservice.dto.EventMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RetryPublisherService {

    private final KafkaTemplate<String, EventMessage> kafkaTemplate;

    public void publishRetry(EventMessage message) {
        kafkaTemplate.send("security.event.retry", message.id().toString(), message);
    }

    public void publishDlq(EventMessage message) {
        kafkaTemplate.send("security.event.dlq", message.id().toString(), message);
    }
}