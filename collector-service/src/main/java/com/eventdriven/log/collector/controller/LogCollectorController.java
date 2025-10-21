package com.eventdriven.log.collector.controller;

import com.eventdriven.log.collector.service.LogCollectorService;
import com.eventdriven.log.common.dto.ApiResponse;
import com.eventdriven.log.common.dto.LogEntryDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Log toplama REST controller
 */
@Slf4j
@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogCollectorController {

    private final LogCollectorService logCollectorService;

    @PostMapping
    public ResponseEntity<ApiResponse<String>> collectLog(@Valid @RequestBody LogEntryDto logEntry) {
        log.debug("Received log entry: {}", logEntry);
        
        String messageId = logCollectorService.collectLog(logEntry);
        
        ApiResponse<String> response = ApiResponse.success("Log accepted for processing", messageId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Collector service is running"));
    }
}

