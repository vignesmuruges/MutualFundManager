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
@Schema(description = "Response containing transaction details")
public class TransactionResponse {

    @Schema(description = "Transaction ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID transactionId;

    @Schema(description = "Username", example = "john.doe")
    private String username;

    @Schema(description = "Mutual fund ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID fundId;

    @Schema(description = "Mutual fund name", example = "ABC Growth Fund")
    private String fundName;

    @Schema(description = "Transaction type", example = "BUY")
    private TransactionType transactionType;

    @Schema(description = "Number of units", example = "100.5000")
    private BigDecimal units;

    @Schema(description = "NAV at transaction time", example = "125.5000")
    private BigDecimal navValue;

    @Schema(description = "Total transaction amount", example = "12612.75")
    private BigDecimal totalAmount;

    @Schema(description = "Transaction date", example = "2025-11-08T10:30:00")
    private LocalDateTime transactionDate;
}
