package com.eventdriven.log.search.repository;

import com.eventdriven.log.search.model.LogDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Log arama repository - Elasticsearch
 */
@Repository
public interface LogSearchRepository extends ElasticsearchRepository<LogDocument, String> {

    List<LogDocument> findByApplication(String application);

    List<LogDocument> findByLevel(String level);

    List<LogDocument> findByApplicationAndLevel(String application, String level);

    List<LogDocument> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    List<LogDocument> findByTraceId(String traceId);

    List<LogDocument> findByEnvironment(String environment);

    List<LogDocument> findByMessageContaining(String message);
}


