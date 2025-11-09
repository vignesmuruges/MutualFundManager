package com.assessment.mutualfundmanager.mutualfund;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import org.junit.jupiter.api.Test;

import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundRequest;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class MutualFundIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private ObjectMapper objectMapper;

    @Test
    @WithMockUser(
            username = "adminuser",
            roles = {"ADMIN"})
    void whenCreateMutualFund_thenFundIsCreated() throws Exception {
        MutualFundRequest request =
                new MutualFundRequest(
                        "HDFC Equity Fund", new BigDecimal("125.5678"), LocalDate.now());

        mockMvc.perform(
                        post("/api/mutual-fund")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("HDFC Equity Fund"))
                .andExpect(jsonPath("$.navValue").value(125.5678))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @WithMockUser(
            username = "adminuser",
            roles = {"ADMIN"})
    void whenCreateDuplicateFund_thenReturnBadRequest() throws Exception {
        MutualFundRequest request =
                new MutualFundRequest("Test Fund 1", new BigDecimal("125.5678"), LocalDate.now());

        mockMvc.perform(
                        post("/api/mutual-fund")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser")
    void whenGetAllMutualFunds_thenReturnFundsList() throws Exception {
        mockMvc.perform(get("/api/mutual-fund").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Test Fund 1"))
                .andExpect(jsonPath("$[1].name").value("Test Fund 2"));
    }

    @Test
    @WithMockUser(username = "testuser")
    void whenGetMutualFundById_thenReturnFund() throws Exception {
        mockMvc.perform(
                        get("/api/mutual-fund/11111111-1111-1111-1111-111111111111")
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Fund 1"))
                .andExpect(jsonPath("$.navValue").value(100.00));
    }

    @Test
    @WithMockUser(
            username = "adminuser",
            roles = {"ADMIN"})
    void whenUpdateNavValues_thenNavIsUpdated() throws Exception {
        MutualFundNavRequest navRequest =
                new MutualFundNavRequest(
                        java.util.UUID.fromString("11111111-1111-1111-1111-111111111111"),
                        BigDecimal.valueOf(110.00));

        mockMvc.perform(
                        put("/api/mutual-fund/nav-update")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(Arrays.asList(navRequest))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].navValue").value(110.00));
    }

    @Test
    @WithMockUser(
            username = "adminuser",
            roles = {"ADMIN"})
    void whenDeleteMutualFund_thenFundIsDeactivated() throws Exception {
        mockMvc.perform(
                        delete("/api/mutual-fund/11111111-1111-1111-1111-111111111111")
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        mockMvc.perform(
                        get("/api/mutual-fund/11111111-1111-1111-1111-111111111111")
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
