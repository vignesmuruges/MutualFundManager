package com.assessment.mutualfundmanager.holdings;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.assessment.mutualfundmanager.exception.MutualFundManagerException;
import com.assessment.mutualfundmanager.holdings.dto.*;
import com.assessment.mutualfundmanager.mutualfund.MutualFund;
import com.assessment.mutualfundmanager.mutualfund.MutualFundRepository;
import com.assessment.mutualfundmanager.user.User;
import com.assessment.mutualfundmanager.user.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HoldingServiceTest {

    @Mock private HoldingRepository holdingRepository;

    @Mock private TransactionRepository transactionRepository;

    @Mock private UserRepository userRepository;

    @Mock private MutualFundRepository mutualFundRepository;

    @Mock private SecurityContext securityContext;

    @Mock private Authentication authentication;

    @InjectMocks private HoldingService holdingService;

    private User testUser;
    private MutualFund testMutualFund;
    private Holding testHolding;
    private Transaction testTransaction;
    private UUID testFundId;

    @BeforeEach
    void setUp() {
        testFundId = UUID.randomUUID();

        testUser =
                User.builder()
                        .id(1L)
                        .username("test.user")
                        .firstName("Test")
                        .lastName("User")
                        .email("test@example.com")
                        .password("password")
                        .isAdmin(false)
                        .isActive(true)
                        .build();

        testMutualFund =
                MutualFund.builder()
                        .fundId(testFundId)
                        .name("HDFC Equity Fund")
                        .navValue(new BigDecimal("125.5678"))
                        .navUpdatedDate(LocalDate.now())
                        .createdBy("admin")
                        .updatedBy("admin")
                        .isActive(true)
                        .build();

        testHolding =
                Holding.builder()
                        .holdingId(UUID.randomUUID())
                        .user(testUser)
                        .mutualFund(testMutualFund)
                        .currentUnits(new BigDecimal("100.0000"))
                        .avgPurchaseNav(new BigDecimal("120.0000"))
                        .realizedProfitLoss(BigDecimal.ZERO)
                        .isActive(true)
                        .createdBy("test.user")
                        .updatedBy("test.user")
                        .build();

        testTransaction =
                Transaction.builder()
                        .transactionId(UUID.randomUUID())
                        .user(testUser)
                        .mutualFund(testMutualFund)
                        .transactionType(TransactionType.BUY)
                        .units(new BigDecimal("100.0000"))
                        .navValue(new BigDecimal("125.5678"))
                        .totalAmount(new BigDecimal("12556.7800"))
                        .transactionDate(LocalDateTime.now())
                        .createdBy("test.user")
                        .build();
    }

    @Test
    void whenProcessBuy_thenCreateNewHoldingSuccessfully() {
        BuyRequest buyRequest = new BuyRequest(testFundId, new BigDecimal("100.0000"));

        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(testMutualFund));
        when(holdingRepository.findByUserIdAndFundIdAndIsActiveTrue(1L, testFundId))
                .thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);
        when(holdingRepository.save(any(Holding.class))).thenReturn(testHolding);

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("test.user");

            TransactionResponse result = holdingService.processBuy(buyRequest);

            assertNotNull(result);
            assertEquals(TransactionType.BUY, result.getTransactionType());
            assertEquals(new BigDecimal("100.0000"), result.getUnits());

            verify(transactionRepository, times(1)).save(any(Transaction.class));
            verify(holdingRepository, times(1)).save(any(Holding.class));
        }
    }

    @Test
    void whenProcessBuyWithExistingHolding_thenUpdateHoldingSuccessfully() {
        BuyRequest buyRequest = new BuyRequest(testFundId, new BigDecimal("50.0000"));

        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(testMutualFund));
        when(holdingRepository.findByUserIdAndFundIdAndIsActiveTrue(1L, testFundId))
                .thenReturn(Optional.of(testHolding));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);
        when(holdingRepository.save(any(Holding.class))).thenReturn(testHolding);

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("test.user");

            TransactionResponse result = holdingService.processBuy(buyRequest);

            assertNotNull(result);
            verify(holdingRepository, times(1)).save(any(Holding.class));
        }
    }

    @Test
    void whenProcessBuyWithZeroUnits_thenThrowException() {
        BuyRequest buyRequest = new BuyRequest(testFundId, BigDecimal.ZERO);

        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(testMutualFund));

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("test.user");

            MutualFundManagerException exception =
                    assertThrows(
                            MutualFundManagerException.class,
                            () -> holdingService.processBuy(buyRequest));

            assertEquals("Units must be greater than 0", exception.getMessage());
        }
    }

    @Test
    void whenProcessSell_thenUpdateHoldingSuccessfully() {
        SellRequest sellRequest = new SellRequest(testFundId, new BigDecimal("50.0000"));

        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(testMutualFund));
        when(holdingRepository.findByUserIdAndFundIdAndIsActiveTrue(1L, testFundId))
                .thenReturn(Optional.of(testHolding));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);
        when(holdingRepository.save(any(Holding.class))).thenReturn(testHolding);

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("test.user");

            TransactionResponse result = holdingService.processSell(sellRequest);

            assertNotNull(result);
            verify(transactionRepository, times(1)).save(any(Transaction.class));
            verify(holdingRepository, times(1)).save(any(Holding.class));
        }
    }

    @Test
    void whenProcessSellWithInsufficientUnits_thenThrowException() {
        SellRequest sellRequest = new SellRequest(testFundId, new BigDecimal("200.0000"));

        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(testMutualFund));
        when(holdingRepository.findByUserIdAndFundIdAndIsActiveTrue(1L, testFundId))
                .thenReturn(Optional.of(testHolding));

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("test.user");

            MutualFundManagerException exception =
                    assertThrows(
                            MutualFundManagerException.class,
                            () -> holdingService.processSell(sellRequest));

            assertTrue(exception.getMessage().contains("Insufficient units"));
        }
    }

    @Test
    void whenProcessSellWithNoHolding_thenThrowException() {
        SellRequest sellRequest = new SellRequest(testFundId, new BigDecimal("50.0000"));

        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(testMutualFund));
        when(holdingRepository.findByUserIdAndFundIdAndIsActiveTrue(1L, testFundId))
                .thenReturn(Optional.empty());

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("test.user");

            MutualFundManagerException exception =
                    assertThrows(
                            MutualFundManagerException.class,
                            () -> holdingService.processSell(sellRequest));

            assertTrue(exception.getMessage().contains("No holding found"));
        }
    }

    @Test
    void whenGetUserHoldings_thenReturnHoldingsList() {
        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(holdingRepository.findByUserIdAndIsActiveTrue(1L))
                .thenReturn(Arrays.asList(testHolding));

        List<HoldingResponse> result = holdingService.getUserHoldings("test.user");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("HDFC Equity Fund", result.get(0).getFundName());

        verify(holdingRepository, times(1)).findByUserIdAndIsActiveTrue(1L);
    }

    @Test
    void whenGetPortfolioSummary_thenReturnSummaryWithCalculations() {
        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(holdingRepository.findByUserIdAndIsActiveTrue(1L))
                .thenReturn(Arrays.asList(testHolding));

        PortfolioSummaryResponse result = holdingService.getPortfolioSummary("test.user");

        assertNotNull(result);
        assertEquals("test.user", result.getUsername());
        assertNotNull(result.getTotalInvestedAmount());
        assertNotNull(result.getTotalCurrentValue());

        verify(holdingRepository, times(1)).findByUserIdAndIsActiveTrue(1L);
    }

    @Test
    void whenGetUserTransactions_thenReturnTransactionsList() {
        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(transactionRepository.findByUserIdOrderByTransactionDateDesc(1L))
                .thenReturn(Arrays.asList(testTransaction));

        List<TransactionResponse> result = holdingService.getUserTransactions("test.user");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TransactionType.BUY, result.get(0).getTransactionType());

        verify(transactionRepository, times(1)).findByUserIdOrderByTransactionDateDesc(1L);
    }

    @Test
    void whenGetUserTransactionsByFund_thenReturnFilteredTransactions() {
        when(userRepository.findByUsername("test.user")).thenReturn(Optional.of(testUser));
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(testMutualFund));
        when(transactionRepository.findByUserIdAndFundIdOrderByTransactionDateDesc(1L, testFundId))
                .thenReturn(Arrays.asList(testTransaction));

        List<TransactionResponse> result =
                holdingService.getUserTransactionsByFund("test.user", testFundId);

        assertNotNull(result);
        assertEquals(1, result.size());

        verify(transactionRepository, times(1))
                .findByUserIdAndFundIdOrderByTransactionDateDesc(1L, testFundId);
    }
}
