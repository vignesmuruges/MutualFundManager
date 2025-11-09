package com.assessment.mutualfundmanager.mutualfund;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavHistoryResponse;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MutualFundControllerTest {

    @Mock private MutualFundService mutualFundService;

    @InjectMocks private MutualFundController mutualFundController;

    private MutualFundRequest mutualFundRequest;
    private MutualFundResponse mutualFundResponse;
    private UUID testFundId;

    @BeforeEach
    void setUp() {
        testFundId = UUID.randomUUID();

        mutualFundRequest =
                new MutualFundRequest(
                        "HDFC Equity Fund", new BigDecimal("125.5678"), LocalDate.now());

        mutualFundResponse =
                new MutualFundResponse(
                        testFundId,
                        "HDFC Equity Fund",
                        new BigDecimal("125.5678"),
                        LocalDate.now(),
                        LocalDateTime.now(),
                        LocalDateTime.now(),
                        "admin",
                        "admin",
                        true);
    }

    @Test
    void whenCreateMutualFund_thenReturnCreatedStatusWithResponse() {
        when(mutualFundService.createMutualFund(any(MutualFundRequest.class)))
                .thenReturn(mutualFundResponse);

        ResponseEntity<MutualFundResponse> response =
                mutualFundController.createMutualFund(mutualFundRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("HDFC Equity Fund", response.getBody().name());
        assertEquals(new BigDecimal("125.5678"), response.getBody().navValue());

        verify(mutualFundService, times(1)).createMutualFund(any(MutualFundRequest.class));
    }

    @Test
    void whenCreateMutualFundCalled_thenInvokeServiceCreateMethod() {
        when(mutualFundService.createMutualFund(any(MutualFundRequest.class)))
                .thenReturn(mutualFundResponse);

        mutualFundController.createMutualFund(mutualFundRequest);

        verify(mutualFundService, times(1)).createMutualFund(mutualFundRequest);
    }

    @Test
    void whenUpdateNavValues_thenReturnOkStatusWithResponseList() {
        MutualFundNavRequest navRequest1 =
                new MutualFundNavRequest(testFundId, new BigDecimal("130.00"));
        MutualFundNavRequest navRequest2 =
                new MutualFundNavRequest(UUID.randomUUID(), new BigDecimal("145.50"));
        List<MutualFundNavRequest> navRequests = Arrays.asList(navRequest1, navRequest2);

        MutualFundResponse response1 =
                new MutualFundResponse(
                        testFundId,
                        "HDFC Equity Fund",
                        new BigDecimal("130.00"),
                        LocalDate.now(),
                        LocalDateTime.now(),
                        LocalDateTime.now(),
                        "admin",
                        "admin",
                        true);
        MutualFundResponse response2 =
                new MutualFundResponse(
                        UUID.randomUUID(),
                        "ICICI Balanced Fund",
                        new BigDecimal("145.50"),
                        LocalDate.now(),
                        LocalDateTime.now(),
                        LocalDateTime.now(),
                        "admin",
                        "admin",
                        true);

        when(mutualFundService.updateNavValues(anyList(), any(LocalDate.class)))
                .thenReturn(Arrays.asList(response1, response2));

        ResponseEntity<List<MutualFundResponse>> response =
                mutualFundController.updateNavValues(navRequests);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());

        verify(mutualFundService, times(1)).updateNavValues(anyList(), any(LocalDate.class));
    }

    @Test
    void whenGetMutualFundById_thenReturnOkStatusWithResponse() {
        when(mutualFundService.getMutualFundById(testFundId)).thenReturn(mutualFundResponse);

        ResponseEntity<MutualFundResponse> response =
                mutualFundController.getMutualFundById(testFundId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(testFundId, response.getBody().fundId());
        assertEquals("HDFC Equity Fund", response.getBody().name());

        verify(mutualFundService, times(1)).getMutualFundById(testFundId);
    }

    @Test
    void whenGetMutualFundByIdCalled_thenInvokeServiceWithCorrectId() {
        when(mutualFundService.getMutualFundById(testFundId)).thenReturn(mutualFundResponse);

        mutualFundController.getMutualFundById(testFundId);

        verify(mutualFundService, times(1)).getMutualFundById(eq(testFundId));
    }

    @Test
    void whenGetAllMutualFunds_thenReturnOkStatusWithList() {
        MutualFundResponse fund1 =
                new MutualFundResponse(
                        testFundId,
                        "HDFC Equity Fund",
                        new BigDecimal("125.50"),
                        LocalDate.now(),
                        LocalDateTime.now(),
                        LocalDateTime.now(),
                        "admin",
                        "admin",
                        true);
        MutualFundResponse fund2 =
                new MutualFundResponse(
                        UUID.randomUUID(),
                        "ICICI Balanced Fund",
                        new BigDecimal("145.75"),
                        LocalDate.now(),
                        LocalDateTime.now(),
                        LocalDateTime.now(),
                        "admin",
                        "admin",
                        true);

        when(mutualFundService.getAllMutualFunds()).thenReturn(Arrays.asList(fund1, fund2));

        ResponseEntity<List<MutualFundResponse>> response =
                mutualFundController.getAllMutualFunds();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("HDFC Equity Fund", response.getBody().get(0).name());
        assertEquals("ICICI Balanced Fund", response.getBody().get(1).name());

        verify(mutualFundService, times(1)).getAllMutualFunds();
    }

    @Test
    void whenGetAllMutualFundsCalled_thenInvokeServiceGetAllMethod() {
        when(mutualFundService.getAllMutualFunds()).thenReturn(Arrays.asList());

        mutualFundController.getAllMutualFunds();

        verify(mutualFundService, times(1)).getAllMutualFunds();
    }

    @Test
    void whenDeleteMutualFund_thenReturnNoContentStatus() {
        doNothing().when(mutualFundService).deleteMutualFund(testFundId);

        ResponseEntity<Void> response = mutualFundController.deleteMutualFund(testFundId);

        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        verify(mutualFundService, times(1)).deleteMutualFund(testFundId);
    }

    @Test
    void whenDeleteMutualFundCalled_thenInvokeServiceWithCorrectId() {
        doNothing().when(mutualFundService).deleteMutualFund(testFundId);

        mutualFundController.deleteMutualFund(testFundId);

        verify(mutualFundService, times(1)).deleteMutualFund(eq(testFundId));
    }

    @Test
    void whenGetNavHistory_thenReturnOkStatusWithHistoryList() {
        MutualFundNavHistoryResponse history1 =
                new MutualFundNavHistoryResponse(
                        1L,
                        new BigDecimal("125.50"),
                        LocalDate.now(),
                        LocalDateTime.now(),
                        "admin");
        MutualFundNavHistoryResponse history2 =
                new MutualFundNavHistoryResponse(
                        2L,
                        new BigDecimal("124.75"),
                        LocalDate.now().minusDays(1),
                        LocalDateTime.now(),
                        "admin");

        when(mutualFundService.getNavHistory(testFundId))
                .thenReturn(Arrays.asList(history1, history2));

        ResponseEntity<List<MutualFundNavHistoryResponse>> response =
                mutualFundController.getNavHistory(testFundId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());

        verify(mutualFundService, times(1)).getNavHistory(testFundId);
    }

    @Test
    void whenGetNavHistoryBetweenDates_thenReturnOkStatusWithFilteredHistory() {
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();

        MutualFundNavHistoryResponse history1 =
                new MutualFundNavHistoryResponse(
                        1L,
                        new BigDecimal("125.50"),
                        LocalDate.now(),
                        LocalDateTime.now(),
                        "admin");
        MutualFundNavHistoryResponse history2 =
                new MutualFundNavHistoryResponse(
                        2L,
                        new BigDecimal("124.75"),
                        LocalDate.now().minusDays(3),
                        LocalDateTime.now(),
                        "admin");

        when(mutualFundService.getNavHistoryBetweenDates(testFundId, startDate, endDate))
                .thenReturn(Arrays.asList(history1, history2));

        ResponseEntity<List<MutualFundNavHistoryResponse>> response =
                mutualFundController.getNavHistoryBetweenDates(testFundId, startDate, endDate);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());

        verify(mutualFundService, times(1))
                .getNavHistoryBetweenDates(testFundId, startDate, endDate);
    }

    @Test
    void whenGetNavHistoryBetweenDatesCalled_thenInvokeServiceWithCorrectParams() {
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();

        when(mutualFundService.getNavHistoryBetweenDates(testFundId, startDate, endDate))
                .thenReturn(Arrays.asList());

        mutualFundController.getNavHistoryBetweenDates(testFundId, startDate, endDate);

        verify(mutualFundService, times(1))
                .getNavHistoryBetweenDates(eq(testFundId), eq(startDate), eq(endDate));
    }
}
