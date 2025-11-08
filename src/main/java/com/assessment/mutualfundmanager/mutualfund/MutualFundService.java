package com.assessment.mutualfundmanager.mutualfund;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.assessment.mutualfundmanager.exception.MutualFundManagerException;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavHistoryResponse;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundResponse;

import static com.assessment.mutualfundmanager.mutualfund.MutualFund.buildMutualFund;
import static com.assessment.mutualfundmanager.mutualfund.MutualFund.toResponse;

@Service
public class MutualFundService {

    private final MutualFundRepository mutualFundRepository;
    private final MutualFundNavHistoryRepository navHistoryRepository;

    public MutualFundService(
            MutualFundRepository mutualFundRepository,
            MutualFundNavHistoryRepository navHistoryRepository) {
        this.mutualFundRepository = mutualFundRepository;
        this.navHistoryRepository = navHistoryRepository;
    }

    public MutualFundResponse createMutualFund(MutualFundRequest request) {
        mutualFundRepository
                .findByNameAndIsActiveTrue(request.name())
                .ifPresent(
                        fund -> {
                            throw new MutualFundManagerException(
                                    "Mutual fund with name '" + request.name() + "' already exists",
                                    "Duplicate Fund Name");
                        });
        String currentUser = getCurrentUsername();
        MutualFund mutualFund = buildMutualFund(request, currentUser);
        MutualFund saved = mutualFundRepository.save(mutualFund);
        return toResponse(saved);
    }

    public MutualFundResponse getMutualFundById(UUID fundId) {
        MutualFund mutualFund =
                mutualFundRepository
                        .findByFundIdAndIsActiveTrue(fundId)
                        .orElseThrow(
                                () ->
                                        new MutualFundManagerException(
                                                "Mutual fund not found with ID: " + fundId,
                                                404,
                                                "Not Found"));
        return toResponse(mutualFund);
    }

    public List<MutualFundResponse> getAllMutualFunds() {
        return mutualFundRepository.findAllByIsActiveTrue().stream()
                .map(MutualFund::toResponse)
                .collect(Collectors.toList());
    }

    public void deleteMutualFund(UUID fundId) {
        MutualFund mutualFund =
                mutualFundRepository
                        .findByFundIdAndIsActiveTrue(fundId)
                        .orElseThrow(
                                () ->
                                        new MutualFundManagerException(
                                                "Mutual fund not found with ID: " + fundId,
                                                404,
                                                "Not Found"));

        String currentUser = getCurrentUsername();
        mutualFund.setActive(false);
        mutualFund.setUpdatedBy(currentUser);
        mutualFundRepository.save(mutualFund);
    }

    public List<MutualFundResponse> updateNavValues(
            List<MutualFundNavRequest> navRequests, LocalDate currentDate) {
        String currentUser = getCurrentUsername();
        return navRequests.stream()
                .map(
                        navRequest -> {
                            MutualFund mutualFund =
                                    getMutualFund(navRequest);
                            saveNavHistory(currentDate, navRequest, mutualFund, currentUser);
                            mutualFund.setNavValue(navRequest.navValue());
                            mutualFund.setNavUpdatedDate(currentDate);
                            mutualFund.setUpdatedBy(currentUser);
                            MutualFund updated = mutualFundRepository.save(mutualFund);
                            return toResponse(updated);
                        })
                .collect(Collectors.toList());
    }

    private void saveNavHistory(LocalDate currentDate, MutualFundNavRequest navRequest, MutualFund mutualFund, String currentUser) {
        MutualFundNavHistory history =
                MutualFundNavHistory.builder()
                        .mutualFund(mutualFund)
                        .navValue(navRequest.navValue())
                        .navDate(currentDate)
                        .createdBy(currentUser)
                        .build();
        navHistoryRepository.save(history);
    }

    private MutualFund getMutualFund(MutualFundNavRequest navRequest) {
        return mutualFundRepository
                .findByFundIdAndIsActiveTrue(navRequest.fundId())
                .orElseThrow(
                        () ->
                                new MutualFundManagerException(
                                        "Mutual fund not found with ID: "
                                                + navRequest.fundId(),
                                        404,
                                        "Not Found"));
    }

    public List<MutualFundNavHistoryResponse> getNavHistory(UUID fundId) {
        return navHistoryRepository.findByMutualFund_FundIdOrderByNavDateDesc(fundId).stream()
                .map(MutualFundNavHistory::toHistoryResponse)
                .collect(Collectors.toList());
    }

    public List<MutualFundNavHistoryResponse> getNavHistoryBetweenDates(
            UUID fundId, LocalDate startDate, LocalDate endDate) {
        return navHistoryRepository
                .findByMutualFund_FundIdAndNavDateBetweenOrderByNavDateDesc(
                        fundId, startDate, endDate)
                .stream()
                .map(MutualFundNavHistory::toHistoryResponse)
                .collect(Collectors.toList());
    }
    
    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
