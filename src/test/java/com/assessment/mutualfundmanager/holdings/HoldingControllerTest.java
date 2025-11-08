package com.assessment.mutualfundmanager.holdings;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import com.assessment.mutualfundmanager.holdings.dto.*;

@ExtendWith(MockitoExtension.class)
class HoldingControllerTest {

    @Mock private HoldingService holdingService;

    @Mock private Authentication authentication;

    @InjectMocks private HoldingController holdingController;

    private BuyRequest buyRequest;
    private SellRequest sellRequest;
    private TransactionResponse transactionResponse;
    private HoldingResponse holdingResponse;
    private PortfolioSummaryResponse portfolioSummaryResponse;
    private UUID testFundId;
    private UUID testHoldingId;

    @BeforeEach
    void setUp() {
        testFundId = UUID.randomUUID();
        testHoldingId = UUID.randomUUID();

        buyRequest = new BuyRequest(testFundId, new BigDecimal("100.0000"));

        sellRequest = new SellRequest(testFundId, new BigDecimal("50.0000"));

        transactionResponse =
                TransactionResponse.builder()
                        .transactionId(UUID.randomUUID())
                        .username("test.user")
                        .fundId(testFundId)
                        .fundName("HDFC Equity Fund")
                        .transactionType(TransactionType.BUY)
                        .units(new BigDecimal("100.0000"))
                        .navValue(new BigDecimal("125.5678"))
                        .totalAmount(new BigDecimal("12556.7800"))
                        .transactionDate(LocalDateTime.now())
                        .build();

        holdingResponse =
                HoldingResponse.builder()
                        .holdingId(testHoldingId)
                        .username("test.user")
                        .fundId(testFundId)
                        .fundName("HDFC Equity Fund")
                        .currentUnits(new BigDecimal("100.0000"))
                        .avgPurchaseNav(new BigDecimal("125.5678"))
                        .currentNav(new BigDecimal("130.0000"))
                        .investedAmount(new BigDecimal("12556.7800"))
                        .currentValue(new BigDecimal("13000.0000"))
                        .unrealizedProfitLoss(new BigDecimal("443.2200"))
                        .realizedProfitLoss(BigDecimal.ZERO)
                        .totalProfitLoss(new BigDecimal("443.2200"))
                        .updatedAt(LocalDateTime.now())
                        .build();

        portfolioSummaryResponse =
                PortfolioSummaryResponse.builder()
                        .username("test.user")
                        .holdings(Arrays.asList(holdingResponse))
                        .totalInvestedAmount(new BigDecimal("12556.7800"))
                        .totalCurrentValue(new BigDecimal("13000.0000"))
                        .totalUnrealizedProfitLoss(new BigDecimal("443.2200"))
                        .totalRealizedProfitLoss(BigDecimal.ZERO)
                        .overallProfitLoss(new BigDecimal("443.2200"))
                        .returnPercentage(new BigDecimal("3.53"))
                        .build();

        lenient().when(authentication.getName()).thenReturn("test.user");
    }

    @Test
    void whenBuyUnits_thenReturnCreatedStatusWithResponse() {
        when(holdingService.processBuy(buyRequest)).thenReturn(transactionResponse);

        ResponseEntity<TransactionResponse> response =
                holdingController.buyUnits(buyRequest, authentication);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(TransactionType.BUY, response.getBody().getTransactionType());
        assertEquals(new BigDecimal("100.0000"), response.getBody().getUnits());

        verify(holdingService, times(1)).processBuy(buyRequest);
    }

    @Test
    void whenSellUnits_thenReturnCreatedStatusWithResponse() {
        TransactionResponse sellResponse =
                TransactionResponse.builder()
                        .transactionId(UUID.randomUUID())
                        .username("test.user")
                        .fundId(testFundId)
                        .fundName("HDFC Equity Fund")
                        .transactionType(TransactionType.SELL)
                        .units(new BigDecimal("50.0000"))
                        .navValue(new BigDecimal("130.0000"))
                        .totalAmount(new BigDecimal("6500.0000"))
                        .transactionDate(LocalDateTime.now())
                        .build();

        when(holdingService.processSell(sellRequest)).thenReturn(sellResponse);

        ResponseEntity<TransactionResponse> response =
                holdingController.sellUnits(sellRequest, authentication);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(TransactionType.SELL, response.getBody().getTransactionType());
        assertEquals(new BigDecimal("50.0000"), response.getBody().getUnits());

        verify(holdingService, times(1)).processSell(sellRequest);
    }

    @Test
    void whenGetUserHoldings_thenReturnOkStatusWithList() {
        when(holdingService.getUserHoldings(anyString()))
                .thenReturn(Arrays.asList(holdingResponse));

        ResponseEntity<List<HoldingResponse>> response =
                holdingController.getUserHoldings(authentication);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("HDFC Equity Fund", response.getBody().get(0).getFundName());

        verify(holdingService, times(1)).getUserHoldings("test.user");
    }

    @Test
    void whenGetPortfolioSummary_thenReturnOkStatusWithSummary() {
        when(holdingService.getPortfolioSummary(anyString()))
                .thenReturn(portfolioSummaryResponse);

        ResponseEntity<PortfolioSummaryResponse> response =
                holdingController.getPortfolioSummary(authentication);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("test.user", response.getBody().getUsername());
        assertEquals(new BigDecimal("3.53"), response.getBody().getReturnPercentage());

        verify(holdingService, times(1)).getPortfolioSummary("test.user");
    }

    @Test
    void whenGetUserTransactions_thenReturnOkStatusWithList() {
        when(holdingService.getUserTransactions(anyString()))
                .thenReturn(Arrays.asList(transactionResponse));

        ResponseEntity<List<TransactionResponse>> response =
                holdingController.getUserTransactions(authentication);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(TransactionType.BUY, response.getBody().get(0).getTransactionType());

        verify(holdingService, times(1)).getUserTransactions("test.user");
    }

    @Test
    void whenGetUserTransactionsByFund_thenReturnOkStatusWithList() {
        when(holdingService.getUserTransactionsByFund(anyString(), any(UUID.class)))
                .thenReturn(Arrays.asList(transactionResponse));

        ResponseEntity<List<TransactionResponse>> response =
                holdingController.getUserTransactionsByFund(testFundId, authentication);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        verify(holdingService, times(1)).getUserTransactionsByFund("test.user", testFundId);
    }
}
