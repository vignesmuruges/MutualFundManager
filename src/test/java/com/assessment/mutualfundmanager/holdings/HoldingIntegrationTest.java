package com.assessment.mutualfundmanager.holdings;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import org.junit.jupiter.api.Test;

import com.assessment.mutualfundmanager.holdings.dto.BuyRequest;
import com.assessment.mutualfundmanager.holdings.dto.SellRequest;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class HoldingIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private ObjectMapper objectMapper;

    // Test Fund 1 UUID from test-data.sql
    private static final UUID TEST_FUND_ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    @WithMockUser(username = "holdinguser")
    void whenBuyUnits_thenHoldingIsCreated() throws Exception {
        BuyRequest request = new BuyRequest(TEST_FUND_ID, new BigDecimal("10.5"));

        mockMvc.perform(
                        post("/api/holdings/buy")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.units").value(10.5))
                .andExpect(jsonPath("$.navValue").value(100.00))
                .andExpect(jsonPath("$.transactionType").value("BUY"));
    }

    @Test
    @WithMockUser(username = "holdinguser")
    void whenBuyMoreUnits_thenHoldingIsUpdated() throws Exception {
        // First purchase at NAV 100.00
        BuyRequest request1 = new BuyRequest(TEST_FUND_ID, new BigDecimal("10.0"));

        mockMvc.perform(
                        post("/api/holdings/buy")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        // Second purchase - average should be calculated
        BuyRequest request2 = new BuyRequest(TEST_FUND_ID, new BigDecimal("10.0"));

        mockMvc.perform(
                        post("/api/holdings/buy")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.units").value(10.0))
                .andExpect(jsonPath("$.transactionType").value("BUY"));
    }

    @Test
    @WithMockUser(username = "holdinguser")
    void whenSellUnits_thenHoldingIsUpdated() throws Exception {
        // First buy units
        BuyRequest buyRequest = new BuyRequest(TEST_FUND_ID, new BigDecimal("10.0"));

        mockMvc.perform(
                post("/api/holdings/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buyRequest)));

        // Then sell some units
        SellRequest sellRequest = new SellRequest(TEST_FUND_ID, new BigDecimal("5.0"));

        mockMvc.perform(
                        post("/api/holdings/sell")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(sellRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.units").value(5.0))
                .andExpect(jsonPath("$.transactionType").value("SELL"));
    }

    @Test
    @WithMockUser(username = "holdinguser")
    void whenSellMoreThanAvailable_thenReturnBadRequest() throws Exception {
        // Buy 10 units
        BuyRequest buyRequest = new BuyRequest(TEST_FUND_ID, new BigDecimal("10.0"));

        mockMvc.perform(
                post("/api/holdings/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buyRequest)));

        // Try to sell 15 units
        SellRequest sellRequest = new SellRequest(TEST_FUND_ID, new BigDecimal("15.0"));

        mockMvc.perform(
                        post("/api/holdings/sell")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(sellRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "holdinguser")
    void whenGetUserHoldings_thenReturnHoldingsList() throws Exception {
        // Buy units in test fund
        BuyRequest request = new BuyRequest(TEST_FUND_ID, new BigDecimal("10.0"));

        mockMvc.perform(
                post("/api/holdings/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(get("/api/holdings").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].currentUnits").value(10.0))
                .andExpect(jsonPath("$[0].fundName").value("Test Fund 1"));
    }

    @Test
    @WithMockUser(username = "holdinguser")
    void whenGetPortfolioSummary_thenReturnSummary() throws Exception {
        // Buy units
        BuyRequest request = new BuyRequest(TEST_FUND_ID, new BigDecimal("10.0"));

        mockMvc.perform(
                post("/api/holdings/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(get("/api/holdings/portfolio").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvestedAmount").value(1000.00))
                .andExpect(jsonPath("$.totalCurrentValue").value(1000.00))
                .andExpect(jsonPath("$.totalUnrealizedProfitLoss").value(0.00));
    }

    @Test
    @WithMockUser(username = "holdinguser")
    void whenGetUserTransactions_thenReturnTransactionsList() throws Exception {
        // Buy units
        BuyRequest request = new BuyRequest(TEST_FUND_ID, new BigDecimal("10.0"));

        mockMvc.perform(
                post("/api/holdings/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(get("/api/holdings/transactions").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].transactionType").value("BUY"))
                .andExpect(jsonPath("$[0].units").value(10.0))
                .andExpect(jsonPath("$[0].navValue").value(100.00));
    }

    @Test
    @WithMockUser(username = "holdinguser")
    void whenGetUserTransactionsByFund_thenReturnFilteredTransactions() throws Exception {
        // Buy units
        BuyRequest request = new BuyRequest(TEST_FUND_ID, new BigDecimal("10.0"));

        mockMvc.perform(
                post("/api/holdings/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(
                        get("/api/holdings/transactions/" + TEST_FUND_ID)
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fundId").value(TEST_FUND_ID.toString()))
                .andExpect(jsonPath("$[0].transactionType").value("BUY"));
    }
}
