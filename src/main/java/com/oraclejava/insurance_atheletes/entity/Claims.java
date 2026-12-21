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

    /** 승인 가능한 최대 금액: 청구금액과 보장 한도 중 작은 값 (둘 다 없으면 null) */
    public BigDecimal getMaxApprovableAmount() {
        BigDecimal limit = items == null ? null : items.getCoverageLimit();
        if (claimAmount == null) return limit;
        return limit == null ? claimAmount : claimAmount.min(limit);
    }

    /** 심사중으로 변경 (이전 심사 결과는 비움) */
    public void startReview() {
        this.claimStatus = ClaimStatus.REVIEWING;
        this.approvedAmount = null;
        this.rejectionReason = null;
    }

    /** 승인 */
    public void approve(BigDecimal approvedAmount) {
        this.claimStatus = ClaimStatus.APPROVED;
        this.approvedAmount = approvedAmount;
        this.rejectionReason = null;
    }

    /** 반려/보완 요청 (기존 데이터와 같이 승인금액은 0) */
    public void reject(String reason) {
        this.claimStatus = ClaimStatus.REJECTED;
        this.approvedAmount = BigDecimal.ZERO;
        this.rejectionReason = reason;
    }

    /** 지급완료로 변경 (지급 내역은 ClaimPayment 로 별도 저장) */
    public void markPaid() {
        this.claimStatus = ClaimStatus.PAID;
    }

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
