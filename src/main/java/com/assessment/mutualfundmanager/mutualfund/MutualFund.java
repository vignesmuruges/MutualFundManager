package com.assessment.mutualfundmanager.mutualfund;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundRequest;
import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "mutual_fund")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MutualFund {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "fund_id", updatable = false, nullable = false)
    private UUID fundId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "nav_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal navValue;

    @Column(name = "nav_updated_date")
    private LocalDate navUpdatedDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @Builder.Default
    @Column(name = "is_active")
    private boolean isActive = true;

    public static MutualFundResponse toResponse(MutualFund mutualFund) {
        return new MutualFundResponse(
                mutualFund.getFundId(),
                mutualFund.getName(),
                mutualFund.getNavValue(),
                mutualFund.getNavUpdatedDate(),
                mutualFund.getCreatedAt(),
                mutualFund.getUpdatedAt(),
                mutualFund.getCreatedBy(),
                mutualFund.getUpdatedBy(),
                mutualFund.isActive());
    }

    public static MutualFund buildMutualFund(MutualFundRequest request, String currentUser) {
        return MutualFund.builder()
                .name(request.name())
                .navValue(request.navValue())
                .navUpdatedDate(request.navUpdatedDate())
                .createdBy(currentUser)
                .updatedBy(currentUser)
                .build();
    }
}
