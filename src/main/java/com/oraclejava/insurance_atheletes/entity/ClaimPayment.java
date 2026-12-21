package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table(name = "claim_payments")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClaimPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long claimPaymentId;
    private BigDecimal paymentAmount;

    private LocalDateTime paymentDate;
    @Enumerated(EnumType.STRING)
    private ClaimPaymentStatus paymentStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id")
    private Claims claims;

    /** 지급 완료 내역 1건 생성 */
    public static ClaimPayment paid(Claims claim, BigDecimal amount, LocalDateTime paymentDate) {
        ClaimPayment payment = new ClaimPayment();
        payment.claims = claim;
        payment.paymentAmount = amount;
        payment.paymentDate = paymentDate;
        payment.paymentStatus = ClaimPaymentStatus.PAID;
        return payment;
    }

    public void update(Long claimPaymentId, Long claimId, BigDecimal paymentAmount,
                       LocalDateTime paymentDate, ClaimPaymentStatus paymentStatus,
                       Claims claims) {
        this.claimPaymentId = claimPaymentId;
        this.paymentAmount = paymentAmount;
        this.paymentDate = paymentDate;
        this.paymentStatus = paymentStatus;
        this.claims = claims;
    }
}
