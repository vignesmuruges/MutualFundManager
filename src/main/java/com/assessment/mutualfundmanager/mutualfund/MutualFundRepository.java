package com.assessment.mutualfundmanager.mutualfund;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MutualFundRepository extends JpaRepository<MutualFund, UUID> {

    Optional<MutualFund> findByFundIdAndIsActiveTrue(UUID fundId);

    List<MutualFund> findAllByIsActiveTrue();

    Optional<MutualFund> findByNameAndIsActiveTrue(String name);
}
