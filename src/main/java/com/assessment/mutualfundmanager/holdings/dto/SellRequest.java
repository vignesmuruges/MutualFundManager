package com.assessment.mutualfundmanager.holdings.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to sell mutual fund units")
public class SellRequest {

    @NotNull(message = "Fund ID is required")
    @Schema(description = "Mutual fund ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID fundId;

    @NotNull(message = "Units is required")
    @DecimalMin(value = "0.0001", message = "Units must be greater than 0")
    @Schema(description = "Number of units to sell", example = "50.5000")
    private BigDecimal units;
}
