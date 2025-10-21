package com.eventdriven.log.processor.service;

import com.eventdriven.log.common.constants.LogLevel;
import com.eventdriven.log.common.dto.LogEntryDto;
import com.eventdriven.log.processor.model.LogDocument;
import com.eventdriven.log.processor.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Log işleme servisi
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogProcessorService {

    private final LogRepository logRepository;

    @Value("${processor.filter.enabled:true}")
    private boolean filterEnabled;

    @Value("${processor.filter.excluded-levels:DEBUG,TRACE}")
    private String excludedLevels;

    public void processLog(LogEntryDto logEntry) {
        try {
            // Null check
            if (logEntry == null) {
                log.warn("Received null log entry, skipping");
                return;
            }

            // Filtreleme
            if (filterEnabled && logEntry.getLevel() != null && shouldFilter(logEntry.getLevel())) {
                log.debug("Log filtered out: level={}, application={}", 
                        logEntry.getLevel(), logEntry.getApplication());
                return;
            }

            // DTO'yu document'e çevir
            LogDocument logDocument = convertToDocument(logEntry);

            // Elasticsearch'e kaydet
            LogDocument saved = logRepository.save(logDocument);
            log.info("Log saved to Elasticsearch: id={}, application={}, level={}", 
                    saved.getId(), saved.getApplication(), saved.getLevel());

        } catch (Exception e) {
            log.error("Failed to process log: {}", logEntry != null ? logEntry.getId() : "unknown", e);
            throw new RuntimeException("Log processing failed", e);
        }
    }

    private boolean shouldFilter(String level) {
        if (level == null || level.isEmpty()) {
            return false;
        }
        List<String> excluded = Arrays.asList(excludedLevels.split(","));
        return excluded.stream()
                .map(String::trim)
                .anyMatch(excludedLevel -> excludedLevel.equalsIgnoreCase(level));
    }

    private LogDocument convertToDocument(LogEntryDto dto) {
        return LogDocument.builder()
                .id(dto.getId())
                .application(dto.getApplication())
                .level(dto.getLevel())
                .message(dto.getMessage())
                .timestamp(dto.getTimestamp())
                .traceId(dto.getTraceId())
                .spanId(dto.getSpanId())
                .host(dto.getHost())
                .environment(dto.getEnvironment())
                .version(dto.getVersion())
                .processedAt(LocalDateTime.now())
                .build();
    }
}

