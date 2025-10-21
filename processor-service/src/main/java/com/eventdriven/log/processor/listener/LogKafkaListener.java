package com.eventdriven.log.processor.listener;

import com.eventdriven.log.common.constants.KafkaConstants;
import com.eventdriven.log.common.dto.LogEntryDto;
import com.eventdriven.log.processor.service.LogProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Kafka mesaj dinleyicisi
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogKafkaListener {

    private final LogProcessorService logProcessorService;

    @KafkaListener(
            topics = KafkaConstants.LOGS_TOPIC,
            groupId = KafkaConstants.GROUP_ID,
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void listen(@Payload LogEntryDto logEntry,
                      @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                      @Header(KafkaHeaders.OFFSET) long offset,
                      Acknowledgment acknowledgment) {
        
        log.debug("Received log from Kafka: id={}, partition={}, offset={}", 
                logEntry.getId(), partition, offset);

        try {
            logProcessorService.processLog(logEntry);
            
            // Manuel commit
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
            
        } catch (Exception e) {
            log.error("Failed to process Kafka message: partition={}, offset={}", 
                    partition, offset, e);
            // Hata durumunda retry mekanizması veya dead letter queue eklenebilir
        }
    }
}


