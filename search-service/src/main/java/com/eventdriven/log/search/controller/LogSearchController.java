package com.eventdriven.log.search.controller;

import com.eventdriven.log.common.dto.ApiResponse;
import com.eventdriven.log.common.dto.SearchRequest;
import com.eventdriven.log.common.dto.SearchResponse;
import com.eventdriven.log.search.service.LogSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * Log arama REST controller
 */
@Slf4j
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class LogSearchController {

    private final LogSearchService logSearchService;

    @GetMapping
    public ResponseEntity<ApiResponse<SearchResponse>> searchLogs(
            @RequestParam(required = false) String application,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String message,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false) String traceId,
            @RequestParam(required = false) String environment,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        log.debug("Search request - application: {}, level: {}, page: {}, size: {}", 
                application, level, page, size);

        SearchRequest searchRequest = SearchRequest.builder()
                .application(application)
                .level(level)
                .message(message)
                .startTime(startTime)
                .endTime(endTime)
                .traceId(traceId)
                .environment(environment)
                .page(page)
                .size(size)
                .build();

        SearchResponse response = logSearchService.searchLogs(searchRequest);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SearchResponse>> searchLogsPost(@RequestBody SearchRequest request) {
        log.debug("POST search request: {}", request);
        
        SearchResponse response = logSearchService.searchLogs(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Search service is running"));
    }
}


