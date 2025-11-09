package com.assessment.mutualfundmanager.mutualfund.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "NAV update request for a mutual fund")
public record MutualFundNavRequest(
        @Schema(
                        description = "Unique fund identifier",
                        example = "123e4567-e89b-12d3-a456-426614174000",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotNull(message = "Fund ID is required")
                UUID fundId,
        @Schema(
                        description = "New NAV value (must be greater than 0)",
                        example = "125.5678",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotNull(message = "NAV value is required")
                @DecimalMin(
                        value = "0.0001",
                        inclusive = true,
                        message = "NAV value must be greater than 0")
                BigDecimal navValue) {}
