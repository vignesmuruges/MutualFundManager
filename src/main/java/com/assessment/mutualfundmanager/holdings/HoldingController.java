package com.assessment.mutualfundmanager.holdings;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.assessment.mutualfundmanager.holdings.dto.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/holdings")
@RequiredArgsConstructor
@Tag(name = "Holdings", description = "Mutual fund holdings and transactions management")
public class HoldingController {

    private final HoldingService holdingService;

    @PostMapping("/buy")
    @Operation(
            summary = "Buy mutual fund units",
            description = "Buy units of a mutual fund at current NAV")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "Units purchased successfully",
                        content =
                                @Content(
                                        mediaType = MediaType.APPLICATION_JSON_VALUE,
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                TransactionResponse.class))),
                @ApiResponse(
                        responseCode = "400",
                        description =
                                "Invalid request - units must be positive or NAV not updated for"
                                        + " today",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "Mutual fund not found",
                        content = @Content)
            })
    public ResponseEntity<TransactionResponse> buyUnits(
            @Valid @RequestBody BuyRequest request, Authentication authentication) {
        TransactionResponse response = holdingService.processBuy(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/sell")
    @Operation(
            summary = "Sell mutual fund units",
            description = "Sell units of a mutual fund at current NAV")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "Units sold successfully",
                        content =
                                @Content(
                                        mediaType = MediaType.APPLICATION_JSON_VALUE,
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                TransactionResponse.class))),
                @ApiResponse(
                        responseCode = "400",
                        description =
                                "Invalid request - insufficient units, units must be positive, or"
                                        + " NAV not updated for today",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "Mutual fund or holding not found",
                        content = @Content)
            })
    public ResponseEntity<TransactionResponse> sellUnits(
            @Valid @RequestBody SellRequest request, Authentication authentication) {
        TransactionResponse response = holdingService.processSell(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(
            summary = "Get user holdings",
            description = "Get all active holdings for the authenticated user")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Holdings retrieved successfully",
                        content =
                                @Content(
                                        mediaType = MediaType.APPLICATION_JSON_VALUE,
                                        schema = @Schema(implementation = HoldingResponse.class))),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "User not found",
                        content = @Content)
            })
    public ResponseEntity<List<HoldingResponse>> getUserHoldings(Authentication authentication) {
        List<HoldingResponse> holdings = holdingService.getUserHoldings(authentication.getName());
        return ResponseEntity.ok(holdings);
    }

    @GetMapping("/portfolio")
    @Operation(
            summary = "Get portfolio summary",
            description =
                    "Get complete portfolio summary with all holdings and profit/loss calculations")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Portfolio summary retrieved successfully",
                        content =
                                @Content(
                                        mediaType = MediaType.APPLICATION_JSON_VALUE,
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                PortfolioSummaryResponse.class))),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "User not found",
                        content = @Content)
            })
    public ResponseEntity<PortfolioSummaryResponse> getPortfolioSummary(
            Authentication authentication) {
        PortfolioSummaryResponse summary =
                holdingService.getPortfolioSummary(authentication.getName());
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/transactions")
    @Operation(
            summary = "Get user transactions",
            description = "Get all transactions for the authenticated user")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Transactions retrieved successfully",
                        content =
                                @Content(
                                        mediaType = MediaType.APPLICATION_JSON_VALUE,
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                TransactionResponse.class))),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "User not found",
                        content = @Content)
            })
    public ResponseEntity<List<TransactionResponse>> getUserTransactions(
            Authentication authentication) {
        List<TransactionResponse> transactions =
                holdingService.getUserTransactions(authentication.getName());
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/{fundId}")
    @Operation(
            summary = "Get transactions by fund",
            description = "Get all transactions for a specific mutual fund")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Fund transactions retrieved successfully",
                        content =
                                @Content(
                                        mediaType = MediaType.APPLICATION_JSON_VALUE,
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                TransactionResponse.class))),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "User or mutual fund not found",
                        content = @Content)
            })
    public ResponseEntity<List<TransactionResponse>> getUserTransactionsByFund(
            @PathVariable UUID fundId, Authentication authentication) {
        List<TransactionResponse> transactions =
                holdingService.getUserTransactionsByFund(authentication.getName(), fundId);
        return ResponseEntity.ok(transactions);
    }
}
