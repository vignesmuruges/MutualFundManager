package com.assessment.mutualfundmanager.mutualfund;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.assessment.mutualfundmanager.mutualfund.dto.MutualFundNavHistoryResponse;
import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "mutual_fund_nav_history")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MutualFundNavHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_id", nullable = false)
    private MutualFund mutualFund;

    @Column(name = "nav_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal navValue;

    @Column(name = "nav_date", nullable = false)
    private LocalDate navDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;

    public static MutualFundNavHistoryResponse toHistoryResponse(MutualFundNavHistory history) {
        return new MutualFundNavHistoryResponse(
                history.getId(),
                history.getNavValue(),
                history.getNavDate(),
                history.getCreatedAt(),
                history.getCreatedBy());
    }
}
