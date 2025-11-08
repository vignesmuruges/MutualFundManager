package com.assessment.mutualfundmanager.mutualfund;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.assessment.mutualfundmanager.exception.MutualFundManagerException;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavHistoryResponse;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundResponse;

@ExtendWith(MockitoExtension.class)
class MutualFundServiceTest {

    @Mock private MutualFundRepository mutualFundRepository;

    @Mock private MutualFundNavHistoryRepository navHistoryRepository;

    @Mock private SecurityContext securityContext;

    @Mock private Authentication authentication;

    @InjectMocks private MutualFundService mutualFundService;

    private MutualFundRequest validMutualFundRequest;
    private MutualFund mutualFund;
    private UUID testFundId;

    @BeforeEach
    void setUp() {
        testFundId = UUID.randomUUID();

        validMutualFundRequest =
                new MutualFundRequest(
                        "HDFC Equity Fund", new BigDecimal("125.5678"), LocalDate.now());

        mutualFund =
                MutualFund.builder()
                        .fundId(testFundId)
                        .name("HDFC Equity Fund")
                        .navValue(new BigDecimal("125.5678"))
                        .navUpdatedDate(LocalDate.now())
                        .createdBy("admin")
                        .updatedBy("admin")
                        .isActive(true)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();
    }

    @Test
    void whenValidMutualFundRequest_thenCreateMutualFundSuccessfully() {
        when(mutualFundRepository.findByNameAndIsActiveTrue(anyString()))
                .thenReturn(Optional.empty());
        when(mutualFundRepository.save(any(MutualFund.class))).thenReturn(mutualFund);

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("admin");

            MutualFundResponse result = mutualFundService.createMutualFund(validMutualFundRequest);

            assertNotNull(result);
            assertEquals("HDFC Equity Fund", result.name());
            assertEquals(new BigDecimal("125.5678"), result.navValue());
            assertTrue(result.isActive());

            verify(mutualFundRepository, times(1)).findByNameAndIsActiveTrue("HDFC Equity Fund");
            verify(mutualFundRepository, times(1)).save(any(MutualFund.class));
        }
    }

    @Test
    void whenDuplicateFundName_thenThrowException() {
        when(mutualFundRepository.findByNameAndIsActiveTrue(anyString()))
                .thenReturn(Optional.of(mutualFund));

        MutualFundManagerException exception =
                assertThrows(
                        MutualFundManagerException.class,
                        () -> mutualFundService.createMutualFund(validMutualFundRequest));

        assertEquals("Mutual fund with name 'HDFC Equity Fund' already exists", exception.getMessage());
        assertEquals("Duplicate Fund Name", exception.getErrorType());

        verify(mutualFundRepository, times(1)).findByNameAndIsActiveTrue("HDFC Equity Fund");
        verify(mutualFundRepository, never()).save(any(MutualFund.class));
    }

    @Test
    void whenValidFundId_thenGetMutualFundByIdSuccessfully() {
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(mutualFund));

        MutualFundResponse result = mutualFundService.getMutualFundById(testFundId);

        assertNotNull(result);
        assertEquals(testFundId, result.fundId());
        assertEquals("HDFC Equity Fund", result.name());
        assertEquals(new BigDecimal("125.5678"), result.navValue());

        verify(mutualFundRepository, times(1)).findByFundIdAndIsActiveTrue(testFundId);
    }

    @Test
    void whenInvalidFundId_thenThrowNotFoundException() {
        UUID invalidId = UUID.randomUUID();
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(invalidId))
                .thenReturn(Optional.empty());

        MutualFundManagerException exception =
                assertThrows(
                        MutualFundManagerException.class,
                        () -> mutualFundService.getMutualFundById(invalidId));

        assertEquals("Mutual fund not found with ID: " + invalidId, exception.getMessage());
        assertEquals(404, exception.getStatusCode());
        assertEquals("Not Found", exception.getErrorType());

        verify(mutualFundRepository, times(1)).findByFundIdAndIsActiveTrue(invalidId);
    }

    @Test
    void whenGetAllMutualFunds_thenReturnAllActiveFunds() {
        MutualFund fund2 =
                MutualFund.builder()
                        .fundId(UUID.randomUUID())
                        .name("ICICI Balanced Fund")
                        .navValue(new BigDecimal("145.75"))
                        .navUpdatedDate(LocalDate.now())
                        .createdBy("admin")
                        .updatedBy("admin")
                        .isActive(true)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();

        when(mutualFundRepository.findAllByIsActiveTrue())
                .thenReturn(Arrays.asList(mutualFund, fund2));

        List<MutualFundResponse> result = mutualFundService.getAllMutualFunds();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("HDFC Equity Fund", result.get(0).name());
        assertEquals("ICICI Balanced Fund", result.get(1).name());

        verify(mutualFundRepository, times(1)).findAllByIsActiveTrue();
    }

    @Test
    void whenGetAllMutualFundsCalled_thenReturnEmptyListIfNoFunds() {
        when(mutualFundRepository.findAllByIsActiveTrue()).thenReturn(Arrays.asList());

        List<MutualFundResponse> result = mutualFundService.getAllMutualFunds();

        assertNotNull(result);
        assertEquals(0, result.size());

        verify(mutualFundRepository, times(1)).findAllByIsActiveTrue();
    }

    @Test
    void whenValidFundId_thenDeleteMutualFundSuccessfully() {
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(mutualFund));
        when(mutualFundRepository.save(any(MutualFund.class))).thenReturn(mutualFund);

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("admin");

            mutualFundService.deleteMutualFund(testFundId);

            verify(mutualFundRepository, times(1)).findByFundIdAndIsActiveTrue(testFundId);
            verify(mutualFundRepository, times(1)).save(any(MutualFund.class));
        }
    }

    @Test
    void whenInvalidFundIdForDelete_thenThrowNotFoundException() {
        UUID invalidId = UUID.randomUUID();
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(invalidId))
                .thenReturn(Optional.empty());

        MutualFundManagerException exception =
                assertThrows(
                        MutualFundManagerException.class,
                        () -> mutualFundService.deleteMutualFund(invalidId));

        assertEquals("Mutual fund not found with ID: " + invalidId, exception.getMessage());
        assertEquals(404, exception.getStatusCode());

        verify(mutualFundRepository, times(1)).findByFundIdAndIsActiveTrue(invalidId);
        verify(mutualFundRepository, never()).save(any(MutualFund.class));
    }

    @Test
    void whenValidNavRequests_thenUpdateNavValuesSuccessfully() {
        UUID fundId2 = UUID.randomUUID();
        MutualFundNavRequest navRequest1 =
                new MutualFundNavRequest(testFundId, new BigDecimal("130.00"));
        MutualFundNavRequest navRequest2 =
                new MutualFundNavRequest(fundId2, new BigDecimal("150.00"));

        MutualFund fund2 =
                MutualFund.builder()
                        .fundId(fundId2)
                        .name("ICICI Balanced Fund")
                        .navValue(new BigDecimal("145.75"))
                        .navUpdatedDate(LocalDate.now())
                        .createdBy("admin")
                        .updatedBy("admin")
                        .isActive(true)
                        .build();

        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(mutualFund));
        when(mutualFundRepository.findByFundIdAndIsActiveTrue(fundId2))
                .thenReturn(Optional.of(fund2));
        when(mutualFundRepository.save(any(MutualFund.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(navHistoryRepository.save(any(MutualFundNavHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("admin");

            List<MutualFundResponse> result =
                    mutualFundService.updateNavValues(
                            Arrays.asList(navRequest1, navRequest2), LocalDate.now());

            assertNotNull(result);
            assertEquals(2, result.size());

            verify(mutualFundRepository, times(1)).findByFundIdAndIsActiveTrue(testFundId);
            verify(mutualFundRepository, times(1)).findByFundIdAndIsActiveTrue(fundId2);
            verify(mutualFundRepository, times(2)).save(any(MutualFund.class));
            verify(navHistoryRepository, times(2)).save(any(MutualFundNavHistory.class));
        }
    }

    @Test
    void whenInvalidFundIdInNavRequest_thenThrowNotFoundException() {
        UUID invalidId = UUID.randomUUID();
        MutualFundNavRequest navRequest =
                new MutualFundNavRequest(invalidId, new BigDecimal("130.00"));

        when(mutualFundRepository.findByFundIdAndIsActiveTrue(invalidId))
                .thenReturn(Optional.empty());

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("admin");

            MutualFundManagerException exception =
                    assertThrows(
                            MutualFundManagerException.class,
                            () ->
                                    mutualFundService.updateNavValues(
                                            Arrays.asList(navRequest), LocalDate.now()));

            assertEquals("Mutual fund not found with ID: " + invalidId, exception.getMessage());
            assertEquals(404, exception.getStatusCode());

            verify(mutualFundRepository, times(1)).findByFundIdAndIsActiveTrue(invalidId);
            verify(mutualFundRepository, never()).save(any(MutualFund.class));
        }
    }

    @Test
    void whenValidFundId_thenGetNavHistorySuccessfully() {
        MutualFundNavHistory history1 =
                MutualFundNavHistory.builder()
                        .id(1L)
                        .mutualFund(mutualFund)
                        .navValue(new BigDecimal("125.50"))
                        .navDate(LocalDate.now())
                        .createdBy("admin")
                        .createdAt(LocalDateTime.now())
                        .build();

        MutualFundNavHistory history2 =
                MutualFundNavHistory.builder()
                        .id(2L)
                        .mutualFund(mutualFund)
                        .navValue(new BigDecimal("124.75"))
                        .navDate(LocalDate.now().minusDays(1))
                        .createdBy("admin")
                        .createdAt(LocalDateTime.now())
                        .build();

        when(navHistoryRepository.findByMutualFund_FundIdOrderByNavDateDesc(testFundId))
                .thenReturn(Arrays.asList(history1, history2));

        List<MutualFundNavHistoryResponse> result =
                mutualFundService.getNavHistory(testFundId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(new BigDecimal("125.50"), result.get(0).navValue());
        assertEquals(new BigDecimal("124.75"), result.get(1).navValue());

        verify(navHistoryRepository, times(1))
                .findByMutualFund_FundIdOrderByNavDateDesc(testFundId);
    }

    @Test
    void whenValidDateRange_thenGetNavHistoryBetweenDatesSuccessfully() {
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();

        MutualFundNavHistory history1 =
                MutualFundNavHistory.builder()
                        .id(1L)
                        .mutualFund(mutualFund)
                        .navValue(new BigDecimal("125.50"))
                        .navDate(LocalDate.now())
                        .createdBy("admin")
                        .createdAt(LocalDateTime.now())
                        .build();

        MutualFundNavHistory history2 =
                MutualFundNavHistory.builder()
                        .id(2L)
                        .mutualFund(mutualFund)
                        .navValue(new BigDecimal("124.75"))
                        .navDate(LocalDate.now().minusDays(3))
                        .createdBy("admin")
                        .createdAt(LocalDateTime.now())
                        .build();

        when(navHistoryRepository.findByMutualFund_FundIdAndNavDateBetweenOrderByNavDateDesc(
                        testFundId, startDate, endDate))
                .thenReturn(Arrays.asList(history1, history2));

        List<MutualFundNavHistoryResponse> result =
                mutualFundService.getNavHistoryBetweenDates(testFundId, startDate, endDate);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(new BigDecimal("125.50"), result.get(0).navValue());
        assertEquals(new BigDecimal("124.75"), result.get(1).navValue());

        verify(navHistoryRepository, times(1))
                .findByMutualFund_FundIdAndNavDateBetweenOrderByNavDateDesc(
                        testFundId, startDate, endDate);
    }

    @Test
    void whenNoHistoryFound_thenReturnEmptyList() {
        when(navHistoryRepository.findByMutualFund_FundIdOrderByNavDateDesc(testFundId))
                .thenReturn(Arrays.asList());

        List<MutualFundNavHistoryResponse> result =
                mutualFundService.getNavHistory(testFundId);

        assertNotNull(result);
        assertEquals(0, result.size());

        verify(navHistoryRepository, times(1))
                .findByMutualFund_FundIdOrderByNavDateDesc(testFundId);
    }

    @Test
    void whenMinimumNavValue_thenCreateMutualFundSuccessfully() {
        MutualFundRequest minNavRequest =
                new MutualFundRequest("Min NAV Fund", new BigDecimal("0.0001"), LocalDate.now());

        MutualFund minNavFund =
                MutualFund.builder()
                        .fundId(UUID.randomUUID())
                        .name("Min NAV Fund")
                        .navValue(new BigDecimal("0.0001"))
                        .navUpdatedDate(LocalDate.now())
                        .createdBy("admin")
                        .updatedBy("admin")
                        .isActive(true)
                        .build();

        when(mutualFundRepository.findByNameAndIsActiveTrue(anyString()))
                .thenReturn(Optional.empty());
        when(mutualFundRepository.save(any(MutualFund.class))).thenReturn(minNavFund);

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("admin");

            MutualFundResponse result = mutualFundService.createMutualFund(minNavRequest);

            assertNotNull(result);
            assertEquals("Min NAV Fund", result.name());
            assertEquals(new BigDecimal("0.0001"), result.navValue());

            verify(mutualFundRepository, times(1)).save(any(MutualFund.class));
        }
    }

    @Test
    void whenMaximumNavValue_thenCreateMutualFundSuccessfully() {
        MutualFundRequest maxNavRequest =
                new MutualFundRequest(
                        "Max NAV Fund", new BigDecimal("999999.9999"), LocalDate.now());

        MutualFund maxNavFund =
                MutualFund.builder()
                        .fundId(UUID.randomUUID())
                        .name("Max NAV Fund")
                        .navValue(new BigDecimal("999999.9999"))
                        .navUpdatedDate(LocalDate.now())
                        .createdBy("admin")
                        .updatedBy("admin")
                        .isActive(true)
                        .build();

        when(mutualFundRepository.findByNameAndIsActiveTrue(anyString()))
                .thenReturn(Optional.empty());
        when(mutualFundRepository.save(any(MutualFund.class))).thenReturn(maxNavFund);

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("admin");

            MutualFundResponse result = mutualFundService.createMutualFund(maxNavRequest);

            assertNotNull(result);
            assertEquals("Max NAV Fund", result.name());
            assertEquals(new BigDecimal("999999.9999"), result.navValue());

            verify(mutualFundRepository, times(1)).save(any(MutualFund.class));
        }
    }

    @Test
    void whenMinimumNavValueInUpdate_thenUpdateSuccessfully() {
        MutualFundNavRequest minNavRequest =
                new MutualFundNavRequest(testFundId, new BigDecimal("0.0001"));

        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(mutualFund));
        when(mutualFundRepository.save(any(MutualFund.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(navHistoryRepository.save(any(MutualFundNavHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("admin");

            List<MutualFundResponse> result =
                    mutualFundService.updateNavValues(
                            Arrays.asList(minNavRequest), LocalDate.now());

            assertNotNull(result);
            assertEquals(1, result.size());

            verify(mutualFundRepository, times(1)).save(any(MutualFund.class));
            verify(navHistoryRepository, times(1)).save(any(MutualFundNavHistory.class));
        }
    }

    @Test
    void whenMaximumNavValueInUpdate_thenUpdateSuccessfully() {
        MutualFundNavRequest maxNavRequest =
                new MutualFundNavRequest(testFundId, new BigDecimal("999999.9999"));

        when(mutualFundRepository.findByFundIdAndIsActiveTrue(testFundId))
                .thenReturn(Optional.of(mutualFund));
        when(mutualFundRepository.save(any(MutualFund.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(navHistoryRepository.save(any(MutualFundNavHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext =
                mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("admin");

            List<MutualFundResponse> result =
                    mutualFundService.updateNavValues(
                            Arrays.asList(maxNavRequest), LocalDate.now());

            assertNotNull(result);
            assertEquals(1, result.size());

            verify(mutualFundRepository, times(1)).save(any(MutualFund.class));
            verify(navHistoryRepository, times(1)).save(any(MutualFundNavHistory.class));
        }
    }
}
