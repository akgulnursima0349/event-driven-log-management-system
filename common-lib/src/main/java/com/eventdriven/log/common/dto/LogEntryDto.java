package com.eventdriven.log.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Log kayıt bilgilerini taşıyan DTO sınıfı
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogEntryDto {

    private String id;

    @NotBlank(message = "Application name cannot be blank")
    private String application;

    @NotBlank(message = "Log level cannot be blank")
    private String level;

    @NotBlank(message = "Log message cannot be blank")
    private String message;

    @NotNull(message = "Timestamp cannot be null")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime timestamp;

    private String traceId;

    private String spanId;

    private String host;

    private String environment;

    private String version;
}

