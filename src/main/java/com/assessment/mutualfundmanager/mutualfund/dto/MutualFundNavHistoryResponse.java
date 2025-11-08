package com.assessment.mutualfundmanager.mutualfund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "NAV history record")
public record MutualFundNavHistoryResponse(
        @Schema(description = "History record ID", example = "1") Long id,
        @Schema(description = "NAV value", example = "125.5678") BigDecimal navValue,
        @Schema(description = "NAV date", example = "2025-11-08") LocalDate navDate,
        @Schema(description = "Record creation timestamp", example = "2025-11-08T10:30:00")
                LocalDateTime createdAt,
        @Schema(description = "Created by username", example = "admin") String createdBy) {}
