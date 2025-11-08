package com.assessment.mutualfundmanager.holdings;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.assessment.mutualfundmanager.mutualfund.MutualFund;
import com.assessment.mutualfundmanager.user.User;

import lombok.*;

@Entity
@Table(
        name = "user_holdings",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id", "fund_id"})})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Holding {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "holding_id")
    private UUID holdingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_id", nullable = false)
    private MutualFund mutualFund;

    @Column(name = "current_units", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal currentUnits = BigDecimal.ZERO;

    @Column(name = "avg_purchase_nav", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal avgPurchaseNav = BigDecimal.ZERO;

    @Column(name = "realized_profit_loss", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal realizedProfitLoss = BigDecimal.ZERO;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", nullable = false)
    private String updatedBy;
}
