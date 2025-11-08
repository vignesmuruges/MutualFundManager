package com.assessment.mutualfundmanager.holdings.dto;

import java.math.BigDecimal;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Portfolio summary with all holdings and totals")
public class PortfolioSummaryResponse {

    @Schema(description = "Username", example = "john.doe")
    private String username;

    @Schema(description = "List of all holdings")
    private List<HoldingResponse> holdings;

    @Schema(description = "Total invested amount across all holdings", example = "50000.00")
    private BigDecimal totalInvestedAmount;

    @Schema(description = "Total current value across all holdings", example = "55000.00")
    private BigDecimal totalCurrentValue;

    @Schema(description = "Total unrealized profit/loss", example = "5000.00")
    private BigDecimal totalUnrealizedProfitLoss;

    @Schema(description = "Total realized profit/loss", example = "1000.00")
    private BigDecimal totalRealizedProfitLoss;

    @Schema(description = "Overall profit/loss (realized + unrealized)", example = "6000.00")
    private BigDecimal overallProfitLoss;

    @Schema(description = "Overall return percentage", example = "12.00")
    private BigDecimal returnPercentage;
}
