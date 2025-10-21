package com.eventdriven.log.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Log arama sonucu için DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {

    private List<LogEntryDto> logs;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
}

