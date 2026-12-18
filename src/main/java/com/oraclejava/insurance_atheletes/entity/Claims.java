package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "insurance_claims")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Claims {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long claimId;
    private String claimNumber;

    private BigDecimal claimAmount;
    private BigDecimal approvedAmount;

    private LocalDateTime claimDate;
    /** insurance_claims 테이블에 processed_at 컬럼이 없어 매핑 제외 */
    @Transient
    private LocalDateTime processedAt;

    private String rejectionReason;
    @Enumerated(EnumType.STRING)
    private ClaimStatus claimStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "injury_id")
    private Injuries injuries;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coverage_id")
    private CoverageItems items;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policies policies;

    @OneToMany(mappedBy = "claims")
    private List<ClaimPayment> claimPay = new ArrayList<>();

    public void update(Long claimId, String claimNumber, BigDecimal claimAmount,
                  BigDecimal approvedAmount, LocalDateTime claimDate,
                  LocalDateTime processedAt, String rejectReason,
                  ClaimStatus claimStatus, Injuries injuries, CoverageItems items,
                  Policies policies, List<ClaimPayment> claimPay) {
        this.claimId = claimId;
        this.claimNumber = claimNumber;
        this.claimAmount = claimAmount;
        this.approvedAmount = approvedAmount;
        this.claimDate = claimDate;
        this.processedAt = processedAt;
        this.rejectionReason = rejectReason;
        this.claimStatus = claimStatus;
        this.injuries = injuries;
        this.items = items;
        this.policies = policies;
        this.claimPay = claimPay;
    }
}
