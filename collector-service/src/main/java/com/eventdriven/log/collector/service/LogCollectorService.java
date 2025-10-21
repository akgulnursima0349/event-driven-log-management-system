package com.eventdriven.log.collector.service;

import com.eventdriven.log.common.constants.KafkaConstants;
import com.eventdriven.log.common.constants.LogLevel;
import com.eventdriven.log.common.dto.LogEntryDto;
import com.eventdriven.log.common.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Log toplama servisi
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogCollectorService {

    private final KafkaTemplate<String, LogEntryDto> kafkaTemplate;

    public String collectLog(LogEntryDto logEntry) {
        // Validasyon
        validateLogEntry(logEntry);

        // ID ve timestamp oluştur
        if (logEntry.getId() == null || logEntry.getId().isEmpty()) {
            logEntry.setId(UUID.randomUUID().toString());
        }

        if (logEntry.getTimestamp() == null) {
            logEntry.setTimestamp(LocalDateTime.now());
        }

        // Kafka'ya asenkron gönder
        String messageId = logEntry.getId();
        CompletableFuture<SendResult<String, LogEntryDto>> future = 
                kafkaTemplate.send(KafkaConstants.LOGS_TOPIC, messageId, logEntry);

        future.whenComplete((result, exception) -> {
            if (exception != null) {
                log.error("Failed to send log to Kafka: {}", messageId, exception);
            } else {
                log.info("Log sent to Kafka successfully: {} at offset: {}", 
                        messageId, result.getRecordMetadata().offset());
            }
        });

        return messageId;
    }

    private void validateLogEntry(LogEntryDto logEntry) {
        if (logEntry == null) {
            throw new ValidationException("Log entry cannot be null");
        }

        if (!LogLevel.isValid(logEntry.getLevel())) {
            throw new ValidationException("Invalid log level: " + logEntry.getLevel());
        }
    }
}

