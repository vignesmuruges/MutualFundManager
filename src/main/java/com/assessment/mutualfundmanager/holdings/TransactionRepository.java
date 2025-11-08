package com.assessment.mutualfundmanager.holdings;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    @Query(
            "SELECT t FROM Transaction t WHERE t.user.id = :userId ORDER BY t.transactionDate"
                    + " DESC")
    List<Transaction> findByUserIdOrderByTransactionDateDesc(@Param("userId") Long userId);

    @Query(
            "SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.mutualFund.fundId ="
                    + " :fundId ORDER BY t.transactionDate DESC")
    List<Transaction> findByUserIdAndFundIdOrderByTransactionDateDesc(
            @Param("userId") Long userId, @Param("fundId") UUID fundId);

    @Query(
            "SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.transactionDate >="
                    + " :startDate AND t.transactionDate <= :endDate ORDER BY t.transactionDate"
                    + " DESC")
    List<Transaction> findByUserIdAndTransactionDateBetween(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(
            "SELECT t FROM Transaction t WHERE t.mutualFund.fundId = :fundId ORDER BY"
                    + " t.transactionDate DESC")
    List<Transaction> findByFundIdOrderByTransactionDateDesc(@Param("fundId") UUID fundId);
}
