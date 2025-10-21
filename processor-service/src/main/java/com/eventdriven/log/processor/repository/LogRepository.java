package com.eventdriven.log.processor.repository;

import com.eventdriven.log.processor.model.LogDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Log repository - Elasticsearch
 */
@Repository
public interface LogRepository extends ElasticsearchRepository<LogDocument, String> {

    List<LogDocument> findByApplication(String application);

    List<LogDocument> findByLevel(String level);

    List<LogDocument> findByApplicationAndLevel(String application, String level);

    List<LogDocument> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    List<LogDocument> findByTraceId(String traceId);
}

