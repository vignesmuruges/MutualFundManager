package com.assessment.mutualfundmanager.holdings.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response containing holding details")
public class HoldingResponse {

    @Schema(description = "Holding ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID holdingId;

    @Schema(description = "Username", example = "john.doe")
    private String username;

    @Schema(description = "Mutual fund ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID fundId;

    @Schema(description = "Mutual fund name", example = "ABC Growth Fund")
    private String fundName;

    @Schema(description = "Current units held", example = "150.5000")
    private BigDecimal currentUnits;

    @Schema(description = "Average purchase NAV", example = "125.5000")
    private BigDecimal avgPurchaseNav;

    @Schema(description = "Current NAV of the fund", example = "135.2500")
    private BigDecimal currentNav;

    @Schema(description = "Total invested amount", example = "18889.75")
    private BigDecimal investedAmount;

    @Schema(description = "Current value of holding", example = "20356.13")
    private BigDecimal currentValue;

    @Schema(description = "Unrealized profit/loss", example = "1466.38")
    private BigDecimal unrealizedProfitLoss;

    @Schema(description = "Realized profit/loss from past sells", example = "250.00")
    private BigDecimal realizedProfitLoss;

    @Schema(description = "Total profit/loss (realized + unrealized)", example = "1716.38")
    private BigDecimal totalProfitLoss;

    @Schema(description = "Last updated timestamp", example = "2025-11-08T10:30:00")
    private LocalDateTime updatedAt;
}
