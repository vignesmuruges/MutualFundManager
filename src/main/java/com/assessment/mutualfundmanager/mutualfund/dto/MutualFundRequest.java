package com.assessment.mutualfundmanager.mutualfund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Mutual fund creation/update request")
public record MutualFundRequest(
        @Schema(
                        description = "Mutual fund name",
                        example = "HDFC Equity Fund",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotNull(message = "Fund name is required")
                String name,
        @Schema(
                        description = "Net Asset Value (must be greater than 0)",
                        example = "125.5678",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotNull(message = "NAV value is required")
                @DecimalMin(
                        value = "0.0001",
                        inclusive = true,
                        message = "NAV value must be greater than 0")
                BigDecimal navValue,
        @Schema(description = "NAV updated date", example = "2025-11-08")
                LocalDate navUpdatedDate) {}
