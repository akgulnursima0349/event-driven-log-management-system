package com.eventdriven.log.search.service;

import com.eventdriven.log.common.dto.LogEntryDto;
import com.eventdriven.log.common.dto.SearchRequest;
import com.eventdriven.log.common.dto.SearchResponse;
import com.eventdriven.log.search.model.LogDocument;
import com.eventdriven.log.search.repository.LogSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Log arama servisi
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogSearchService {

    private final LogSearchRepository logSearchRepository;

    public SearchResponse searchLogs(SearchRequest request) {
        log.debug("Searching logs with criteria: {}", request);

        // Null check
        if (request == null) {
            request = new SearchRequest();
        }

        List<LogDocument> documents = performSearch(request);
        
        // Pagination
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        
        int start = page * size;
        int end = Math.min(start + size, documents.size());
        
        List<LogDocument> pageDocuments = start < documents.size() 
                ? documents.subList(start, end) 
                : new ArrayList<>();

        List<LogEntryDto> logs = pageDocuments.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return SearchResponse.builder()
                .logs(logs)
                .totalElements(documents.size())
                .totalPages((int) Math.ceil((double) documents.size() / size))
                .currentPage(page)
                .pageSize(size)
                .build();
    }

    private List<LogDocument> performSearch(SearchRequest request) {
        // Basit arama mantığı - gerçek uygulamada Elasticsearch query kullanılmalı
        List<LogDocument> results = new ArrayList<>();

        if (request.getApplication() != null && request.getLevel() != null) {
            results = logSearchRepository.findByApplicationAndLevel(
                    request.getApplication(), request.getLevel());
        } else if (request.getApplication() != null) {
            results = logSearchRepository.findByApplication(request.getApplication());
        } else if (request.getLevel() != null) {
            results = logSearchRepository.findByLevel(request.getLevel());
        } else if (request.getTraceId() != null) {
            results = logSearchRepository.findByTraceId(request.getTraceId());
        } else if (request.getEnvironment() != null) {
            results = logSearchRepository.findByEnvironment(request.getEnvironment());
        } else if (request.getMessage() != null) {
            results = logSearchRepository.findByMessageContaining(request.getMessage());
        } else if (request.getStartTime() != null && request.getEndTime() != null) {
            results = logSearchRepository.findByTimestampBetween(
                    request.getStartTime(), request.getEndTime());
        } else {
            // Tüm loglar (dikkatli kullanılmalı)
            Pageable pageable = PageRequest.of(0, 100, Sort.by("timestamp").descending());
            Page<LogDocument> page = logSearchRepository.findAll(pageable);
            results = page.getContent();
        }

        return results;
    }

    private LogEntryDto convertToDto(LogDocument document) {
        return LogEntryDto.builder()
                .id(document.getId())
                .application(document.getApplication())
                .level(document.getLevel())
                .message(document.getMessage())
                .timestamp(document.getTimestamp())
                .traceId(document.getTraceId())
                .spanId(document.getSpanId())
                .host(document.getHost())
                .environment(document.getEnvironment())
                .version(document.getVersion())
                .build();
    }
}

