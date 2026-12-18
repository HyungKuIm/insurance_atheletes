package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table(name = "claim_payments")
@Entity
@Data
public class ClaimPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long claimPaymentId;
    private Long claimId;
    private BigDecimal paymentAmount;
    private LocalDateTime paymentDate;
    @Enumerated(EnumType.STRING)
    private ClaimPaymentStatus paymentStatus;

    @ManyToOne
    private Claims claims;
}
