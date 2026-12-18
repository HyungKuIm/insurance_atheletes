package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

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

    public void update(Long paymentId, BigDecimal paymentAmount, LocalDate dueDate,
                    LocalDateTime paidAt, PaymentMethod paymentMethod,
                    PaymentStatus paymentStatus, Policies policies) {
        this.paymentId = paymentId;
        this.paymentAmount = paymentAmount;
        this.dueDate = dueDate;
        this.paidAt = paidAt;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.policies = policies;
    }
}
