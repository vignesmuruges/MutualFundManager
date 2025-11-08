package com.assessment.mutualfundmanager.holdings;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;

import com.assessment.mutualfundmanager.holdings.dto.TransactionResponse;
import com.assessment.mutualfundmanager.holdings.dto.TransactionType;
import com.assessment.mutualfundmanager.mutualfund.MutualFund;
import com.assessment.mutualfundmanager.user.User;

import lombok.*;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "transaction_id")
    private UUID transactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_id", nullable = false)
    private MutualFund mutualFund;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 10)
    private TransactionType transactionType;

    @Column(name = "units", nullable = false, precision = 19, scale = 4)
    private BigDecimal units;

    @Column(name = "nav_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal navValue;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalAmount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    public TransactionResponse toTransactionResponse() {
        return TransactionResponse.builder()
                .transactionId(this.getTransactionId())
                .username(this.getUser().getUsername())
                .fundId(this.getMutualFund().getFundId())
                .fundName(this.getMutualFund().getName())
                .transactionType(this.getTransactionType())
                .units(this.getUnits())
                .navValue(this.getNavValue())
                .totalAmount(this.getTotalAmount())
                .transactionDate(this.getTransactionDate())
                .build();
    }
}
