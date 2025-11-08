package com.assessment.mutualfundmanager.mutualfund;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavHistoryResponse;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/mutual-fund")
@Tag(
        name = "Mutual Fund Management",
        description = "APIs for managing mutual funds, NAV values, and fund information")
public class MutualFundController {

    private final MutualFundService mutualFundService;

    public MutualFundController(MutualFundService mutualFundService) {
        this.mutualFundService = mutualFundService;
    }

    @Operation(
            summary = "Create a new mutual fund (Admin only)",
            description =
                    "Creates a new mutual fund with name, NAV value, and NAV updated date. Only accessible by admin users.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "Mutual fund created successfully",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                MutualFundResponse.class))),
                @ApiResponse(
                        responseCode = "400",
                        description = "Invalid input - duplicate fund name",
                        content = @Content),
                @ApiResponse(
                        responseCode = "403",
                        description = "Forbidden - Admin access required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<MutualFundResponse> createMutualFund(
            @Valid @RequestBody MutualFundRequest request) {
        MutualFundResponse response = mutualFundService.createMutualFund(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Bulk update NAV values (Admin only)",
            description =
                    "Updates NAV values for multiple mutual funds in a single request. NAV date is automatically set to current date. Only accessible by admin users.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "NAV values updated successfully",
                        content = @Content(mediaType = "application/json")),
                @ApiResponse(
                        responseCode = "404",
                        description = "One or more mutual funds not found",
                        content = @Content),
                @ApiResponse(
                        responseCode = "403",
                        description = "Forbidden - Admin access required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/nav-update")
    public ResponseEntity<List<MutualFundResponse>> updateNavValues(
            @Valid @RequestBody List<MutualFundNavRequest> navRequests) {
        List<MutualFundResponse> responses =
                mutualFundService.updateNavValues(navRequests, LocalDate.now());
        return ResponseEntity.ok(responses);
    }

    @Operation(
            summary = "Get mutual fund by ID",
            description = "Retrieves mutual fund details by its unique fund ID.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Mutual fund retrieved successfully",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                MutualFundResponse.class))),
                @ApiResponse(
                        responseCode = "404",
                        description = "Mutual fund not found",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @GetMapping("/{fundId}")
    public ResponseEntity<MutualFundResponse> getMutualFundById(@PathVariable UUID fundId) {
        MutualFundResponse response = mutualFundService.getMutualFundById(fundId);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get all mutual funds",
            description = "Retrieves a list of all active mutual funds.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Mutual funds retrieved successfully",
                        content = @Content(mediaType = "application/json")),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @GetMapping
    public ResponseEntity<List<MutualFundResponse>> getAllMutualFunds() {
        List<MutualFundResponse> funds = mutualFundService.getAllMutualFunds();
        return ResponseEntity.ok(funds);
    }

    @Operation(
            summary = "Delete a mutual fund (Admin only)",
            description =
                    "Deactivates a mutual fund by setting its isActive flag to false. The fund remains in the system but is marked as inactive. Only accessible by admin users.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "204",
                        description = "Mutual fund deactivated successfully",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "Mutual fund not found",
                        content = @Content),
                @ApiResponse(
                        responseCode = "403",
                        description = "Forbidden - Admin access required",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{fundId}")
    public ResponseEntity<Void> deleteMutualFund(@PathVariable UUID fundId) {
        mutualFundService.deleteMutualFund(fundId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Get NAV history for a mutual fund",
            description =
                    "Retrieves complete NAV history for a specific mutual fund, ordered by date descending.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "NAV history retrieved successfully",
                        content = @Content(mediaType = "application/json")),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @GetMapping("/{fundId}/nav-history")
    public ResponseEntity<List<MutualFundNavHistoryResponse>> getNavHistory(
            @PathVariable UUID fundId) {
        List<MutualFundNavHistoryResponse> history = mutualFundService.getNavHistory(fundId);
        return ResponseEntity.ok(history);
    }

    @Operation(
            summary = "Get NAV history for a date range",
            description = "Retrieves NAV history for a specific mutual fund within a date range.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "NAV history retrieved successfully",
                        content = @Content(mediaType = "application/json")),
                @ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - authentication required",
                        content = @Content)
            })
    @GetMapping("/{fundId}/nav-history/date-range")
    public ResponseEntity<List<MutualFundNavHistoryResponse>> getNavHistoryBetweenDates(
            @PathVariable UUID fundId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<MutualFundNavHistoryResponse> history =
                mutualFundService.getNavHistoryBetweenDates(fundId, startDate, endDate);
        return ResponseEntity.ok(history);
    }
}
