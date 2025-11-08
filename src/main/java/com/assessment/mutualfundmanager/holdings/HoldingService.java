package com.assessment.mutualfundmanager.holdings;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.assessment.mutualfundmanager.exception.MutualFundManagerException;
import com.assessment.mutualfundmanager.holdings.dto.*;
import com.assessment.mutualfundmanager.mutualfund.MutualFund;
import com.assessment.mutualfundmanager.mutualfund.MutualFundRepository;
import com.assessment.mutualfundmanager.user.User;
import com.assessment.mutualfundmanager.user.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class HoldingService {

    private final HoldingRepository holdingRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final MutualFundRepository mutualFundRepository;

    @Transactional
    public TransactionResponse processBuy(BuyRequest request) {
        String username = getCurrentUsername();
        User user = getUserByUsername(username);
        MutualFund mutualFund = getMutualFundById(request.getFundId());
        validateNavUpdatedToday(mutualFund);
        if (request.getUnits().compareTo(BigDecimal.ZERO) <= 0) {
            throw new MutualFundManagerException("Units must be greater than 0");
        }
        BigDecimal totalAmount =
                request.getUnits()
                        .multiply(mutualFund.getNavValue())
                        .setScale(4, RoundingMode.HALF_UP);
        Transaction transaction =
                Transaction.builder()
                        .user(user)
                        .mutualFund(mutualFund)
                        .transactionType(TransactionType.BUY)
                        .units(request.getUnits())
                        .navValue(mutualFund.getNavValue())
                        .totalAmount(totalAmount)
                        .transactionDate(LocalDateTime.now())
                        .createdBy(username)
                        .build();
        transaction = transactionRepository.save(transaction);
        Holding holding =
                holdingRepository
                        .findByUserIdAndFundIdAndIsActiveTrue(user.getId(), mutualFund.getFundId())
                        .orElse(null);
        if (holding == null) {
            holding =
                    Holding.builder()
                            .user(user)
                            .mutualFund(mutualFund)
                            .currentUnits(request.getUnits())
                            .avgPurchaseNav(mutualFund.getNavValue())
                            .realizedProfitLoss(BigDecimal.ZERO)
                            .isActive(true)
                            .createdBy(username)
                            .updatedBy(username)
                            .build();
        } else {
            BigDecimal existingInvestment =
                    holding.getCurrentUnits().multiply(holding.getAvgPurchaseNav());
            BigDecimal newInvestment = totalAmount;
            BigDecimal totalInvestment = existingInvestment.add(newInvestment);
            BigDecimal newTotalUnits = holding.getCurrentUnits().add(request.getUnits());
            BigDecimal newAvgNav = totalInvestment.divide(newTotalUnits, 4, RoundingMode.HALF_UP);
            holding.setCurrentUnits(newTotalUnits);
            holding.setAvgPurchaseNav(newAvgNav);
            holding.setUpdatedBy(username);
        }
        holdingRepository.save(holding);
        log.info(
                "User {} bought {} units of fund {} at NAV {} for total amount {}",
                username,
                request.getUnits(),
                mutualFund.getName(),
                mutualFund.getNavValue(),
                totalAmount);
        return transaction.toTransactionResponse();
    }

    @Transactional
    public TransactionResponse processSell(SellRequest request) {
        String username = getCurrentUsername();
        User user = getUserByUsername(username);
        MutualFund mutualFund = getMutualFundById(request.getFundId());
        validateNavUpdatedToday(mutualFund);
        if (request.getUnits().compareTo(BigDecimal.ZERO) <= 0) {
            throw new MutualFundManagerException("Units must be greater than 0");
        }
        Holding holding =
                holdingRepository
                        .findByUserIdAndFundIdAndIsActiveTrue(user.getId(), mutualFund.getFundId())
                        .orElseThrow(
                                () ->
                                        new MutualFundManagerException(
                                                "No holding found for fund: "
                                                        + mutualFund.getName()));

        if (holding.getCurrentUnits().compareTo(request.getUnits()) < 0) {
            throw new MutualFundManagerException(
                    String.format(
                            "Insufficient units. Available: %s, Requested: %s",
                            holding.getCurrentUnits(), request.getUnits()));
        }
        BigDecimal totalAmount =
                request.getUnits()
                        .multiply(mutualFund.getNavValue())
                        .setScale(4, RoundingMode.HALF_UP);
        BigDecimal costBasis =
                request.getUnits()
                        .multiply(holding.getAvgPurchaseNav())
                        .setScale(4, RoundingMode.HALF_UP);
        BigDecimal profitLoss = totalAmount.subtract(costBasis);
        Transaction transaction =
                Transaction.builder()
                        .user(user)
                        .mutualFund(mutualFund)
                        .transactionType(TransactionType.SELL)
                        .units(request.getUnits())
                        .navValue(mutualFund.getNavValue())
                        .totalAmount(totalAmount)
                        .transactionDate(LocalDateTime.now())
                        .createdBy(username)
                        .build();
        transaction = transactionRepository.save(transaction);
        BigDecimal remainingUnits = holding.getCurrentUnits().subtract(request.getUnits());
        holding.setCurrentUnits(remainingUnits);
        holding.setRealizedProfitLoss(holding.getRealizedProfitLoss().add(profitLoss));
        holding.setUpdatedBy(username);
        holdingRepository.save(holding);
        log.info(
                "User {} sold {} units of fund {} at NAV {} for total amount {}. Profit/Loss: {}",
                username,
                request.getUnits(),
                mutualFund.getName(),
                mutualFund.getNavValue(),
                totalAmount,
                profitLoss);
        return transaction.toTransactionResponse();
    }

    public List<HoldingResponse> getUserHoldings(String username) {
        User user = getUserByUsername(username);
        List<Holding> holdings = holdingRepository.findByUserIdAndIsActiveTrue(user.getId());
        return holdings.stream().map(this::toHoldingResponse).toList();
    }

    public PortfolioSummaryResponse getPortfolioSummary(String username) {
        List<HoldingResponse> holdings = getUserHoldings(username);
        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal totalCurrent = BigDecimal.ZERO;
        BigDecimal totalUnrealized = BigDecimal.ZERO;
        BigDecimal totalRealized = BigDecimal.ZERO;
        for (HoldingResponse holding : holdings) {
            totalInvested = totalInvested.add(holding.getInvestedAmount());
            totalCurrent = totalCurrent.add(holding.getCurrentValue());
            totalUnrealized = totalUnrealized.add(holding.getUnrealizedProfitLoss());
            totalRealized = totalRealized.add(holding.getRealizedProfitLoss());
        }
        BigDecimal overallProfitLoss = totalRealized.add(totalUnrealized);
        BigDecimal returnPercentage = BigDecimal.ZERO;
        if (totalInvested.compareTo(BigDecimal.ZERO) > 0) {
            returnPercentage =
                    overallProfitLoss
                            .divide(totalInvested, 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100))
                            .setScale(2, RoundingMode.HALF_UP);
        }
        return PortfolioSummaryResponse.builder()
                .username(username)
                .holdings(holdings)
                .totalInvestedAmount(totalInvested)
                .totalCurrentValue(totalCurrent)
                .totalUnrealizedProfitLoss(totalUnrealized)
                .totalRealizedProfitLoss(totalRealized)
                .overallProfitLoss(overallProfitLoss)
                .returnPercentage(returnPercentage)
                .build();
    }

    public List<TransactionResponse> getUserTransactions(String username) {
        User user = getUserByUsername(username);
        List<Transaction> transactions =
                transactionRepository.findByUserIdOrderByTransactionDateDesc(user.getId());
        return transactions.stream().map(Transaction::toTransactionResponse).toList();
    }

    public List<TransactionResponse> getUserTransactionsByFund(String username, UUID fundId) {
        User user = getUserByUsername(username);
        MutualFund mutualFund = getMutualFundById(fundId);
        List<Transaction> transactions =
                transactionRepository.findByUserIdAndFundIdOrderByTransactionDateDesc(
                        user.getId(), mutualFund.getFundId());

        return transactions.stream().map(Transaction::toTransactionResponse).toList();
    }

    private HoldingResponse toHoldingResponse(Holding holding) {
        BigDecimal currentNav = holding.getMutualFund().getNavValue();
        BigDecimal investedAmount =
                holding.getCurrentUnits()
                        .multiply(holding.getAvgPurchaseNav())
                        .setScale(4, RoundingMode.HALF_UP);
        BigDecimal currentValue =
                holding.getCurrentUnits().multiply(currentNav).setScale(4, RoundingMode.HALF_UP);
        BigDecimal unrealizedProfitLoss = currentValue.subtract(investedAmount);
        BigDecimal totalProfitLoss = holding.getRealizedProfitLoss().add(unrealizedProfitLoss);
        return HoldingResponse.builder()
                .holdingId(holding.getHoldingId())
                .username(holding.getUser().getUsername())
                .fundId(holding.getMutualFund().getFundId())
                .fundName(holding.getMutualFund().getName())
                .currentUnits(holding.getCurrentUnits())
                .avgPurchaseNav(holding.getAvgPurchaseNav())
                .currentNav(currentNav)
                .investedAmount(investedAmount)
                .currentValue(currentValue)
                .unrealizedProfitLoss(unrealizedProfitLoss)
                .realizedProfitLoss(holding.getRealizedProfitLoss())
                .totalProfitLoss(totalProfitLoss)
                .updatedAt(holding.getUpdatedAt())
                .build();
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    private User getUserByUsername(String username) {
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> new MutualFundManagerException("User not found: " + username));
    }

    private MutualFund getMutualFundById(UUID fundId) {
        return mutualFundRepository
                .findByFundIdAndIsActiveTrue(fundId)
                .orElseThrow(() -> new MutualFundManagerException("Mutual fund not found"));
    }

    private void validateNavUpdatedToday(MutualFund mutualFund) {
        if (mutualFund.getNavUpdatedDate() == null) {
            throw new MutualFundManagerException(
                    String.format(
                            "NAV not available for fund '%s'. Please wait for NAV update.",
                            mutualFund.getName()));
        }

        LocalDate navDate = mutualFund.getNavUpdatedDate();
        LocalDate today = LocalDate.now();

        if (navDate.isBefore(today)) {
            throw new MutualFundManagerException(
                    String.format(
                            "Cannot trade using outdated NAV. Fund '%s' NAV last updated on %s. "
                                    + "Please wait for today's NAV update.",
                            mutualFund.getName(), navDate));
        }

        if (navDate.isAfter(today)) {
            throw new MutualFundManagerException(
                    String.format(
                            "Cannot trade using future NAV. Fund '%s' has invalid NAV date: %s",
                            mutualFund.getName(), navDate));
        }

        log.debug(
                "NAV validation passed for fund '{}'. NAV updated on: {}",
                mutualFund.getName(),
                navDate);
    }
}
