package com.assessment.mutualfundmanager.mutualfund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Mutual fund creation/update request")
public record MutualFundRequest(
        @Schema(
                        description = "Mutual fund name",
                        example = "HDFC Equity Fund",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                String name,
        @Schema(
                        description = "Net Asset Value",
                        example = "125.5678",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                BigDecimal navValue,
        @Schema(description = "NAV updated date", example = "2025-11-08")
                LocalDate navUpdatedDate) {}
