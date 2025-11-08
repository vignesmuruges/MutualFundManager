package com.assessment.mutualfundmanager.holdings;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HoldingRepository extends JpaRepository<Holding, UUID> {

    @Query(
            "SELECT h FROM Holding h WHERE h.user.id = :userId AND h.isActive = true ORDER BY"
                    + " h.mutualFund.name")
    List<Holding> findByUserIdAndIsActiveTrue(@Param("userId") Long userId);

    @Query(
            "SELECT h FROM Holding h WHERE h.user.id = :userId AND h.mutualFund.fundId ="
                    + " :fundId AND h.isActive = true")
    Optional<Holding> findByUserIdAndFundIdAndIsActiveTrue(
            @Param("userId") Long userId, @Param("fundId") UUID fundId);

    @Query(
            "SELECT h FROM Holding h WHERE h.mutualFund.fundId = :fundId AND h.isActive = true"
                    + " ORDER BY h.user.username")
    List<Holding> findByFundIdAndIsActiveTrue(@Param("fundId") UUID fundId);

    @Query(
            "SELECT h FROM Holding h WHERE h.user.id = :userId AND h.currentUnits > 0 AND"
                    + " h.isActive = true ORDER BY h.mutualFund.name")
    List<Holding> findActiveHoldingsWithUnits(@Param("userId") Long userId);
}
