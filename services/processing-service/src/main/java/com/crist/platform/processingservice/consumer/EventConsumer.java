package com.crist.platform.processingservice.consumer;

import com.crist.platform.processingservice.dto.EventMessage;
import com.crist.platform.processingservice.service.EventProcessingService;
import com.crist.platform.processingservice.service.RetryPublisherService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventConsumer {

    private static final int MAX_RETRIES = 3;

    private final EventProcessingService eventProcessingService;
    private final RetryPublisherService retryPublisherService;

    @KafkaListener(topics = "security.event.ingested", groupId = "security-processors")
    public void consumeMain(EventMessage message) {
        handleMessage(message);
    }

    @KafkaListener(topics = "security.event.retry", groupId = "security-processors-retry")
    public void consumeRetry(EventMessage message) {
        handleMessage(message);
    }

    @KafkaListener(topics = "security.event.dlq", groupId = "security-processors-dlq")
    public void consumeDlq(EventMessage message) {
        System.err.println("DLQ EVENT RECEIVED: " + message);
    }

    private void handleMessage(EventMessage message) {
        try {
            eventProcessingService.process(message);
        } catch (Exception ex) {
            int currentRetryCount = message.retryCount() == null ? 0 : message.retryCount();

            if (currentRetryCount >= MAX_RETRIES) {
                retryPublisherService.publishDlq(
                        new EventMessage(
                                message.id(),
                                message.source(),
                                message.eventType(),
                                message.severity(),
                                message.payload(),
                                message.status(),
                                message.createdAt(),
                                currentRetryCount
                        )
                );
                return;
            }

            retryPublisherService.publishRetry(
                    new EventMessage(
                            message.id(),
                            message.source(),
                            message.eventType(),
                            message.severity(),
                            message.payload(),
                            message.status(),
                            message.createdAt(),
                            currentRetryCount + 1
                    )
            );
        }
    }
}