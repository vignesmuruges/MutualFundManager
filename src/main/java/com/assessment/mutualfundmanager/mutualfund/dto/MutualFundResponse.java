package com.assessment.mutualfundmanager.mutualfund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Mutual fund response")
public record MutualFundResponse(
        @Schema(
                        description = "Unique fund identifier",
                        example = "123e4567-e89b-12d3-a456-426614174000")
                UUID fundId,
        @Schema(description = "Mutual fund name", example = "HDFC Equity Fund") String name,
        @Schema(description = "Net Asset Value", example = "125.5678") BigDecimal navValue,
        @Schema(description = "NAV updated date", example = "2025-11-08") LocalDate navUpdatedDate,
        @Schema(description = "Creation timestamp", example = "2025-11-08T10:30:00")
                LocalDateTime createdAt,
        @Schema(description = "Last update timestamp", example = "2025-11-08T15:45:00")
                LocalDateTime updatedAt,
        @Schema(description = "Created by username", example = "admin") String createdBy,
        @Schema(description = "Last updated by username", example = "admin") String updatedBy,
        @Schema(description = "Active status", example = "true") boolean isActive) {}
