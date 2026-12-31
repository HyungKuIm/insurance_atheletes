package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Table(name = "premium_payments")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payments {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    private BigDecimal paymentAmount;

    private LocalDate dueDate;
    private LocalDateTime paidAt;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policies policies;

    public static Payments create(
            Policies policies,
            BigDecimal paymentAmount,
            LocalDate dueDate) {

        Payments payments = new Payments();

        payments.policies = policies;
        payments.paymentAmount = paymentAmount;
        payments.dueDate = dueDate;
        payments.paymentStatus = PaymentStatus.UNPAID;

        payments.paidAt = null;
        payments.paymentMethod = null;

        return payments;
    }

    public void update(Long paymentId, BigDecimal paymentAmount, LocalDate dueDate,
                    LocalDateTime paidAt, PaymentMethod paymentMethod,
                    PaymentStatus paymentStatus, Policies policies) {
        //this.paymentId = paymentId;
        this.paymentAmount = paymentAmount;
        this.dueDate = dueDate;
        this.paidAt = paidAt;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.policies = policies;
    }

    public void pay(PaymentMethod paymentMethod) {

        if (this.paymentStatus != PaymentStatus.UNPAID) {
            throw new IllegalStateException(
                    "납부 가능 상태가 아닙니다."
            );
        }

        this.paymentMethod = Objects.requireNonNull(paymentMethod);
        this.paidAt = LocalDateTime.now();
        this.paymentStatus = PaymentStatus.PAID;
    }
}
