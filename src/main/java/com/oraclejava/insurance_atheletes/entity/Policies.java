package com.oraclejava.insurance_atheletes.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "insurance_policies")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Policies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long policyId;
    private BigDecimal monthlyPremium;

    private String policyNumber;
    private String cancelReason;

    /** DB 컬럼명이 'canceled_data'(오타) */
    @Column(name = "canceled_data")
    private LocalDate canceledDate;
    private LocalDateTime createdAt;
    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private PolicyStatus policyStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_policy_id")
    private Policies policies;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Products product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "athlete_id")
    private Athlete athlete;

    @OneToMany(mappedBy = "policies")
    private List<Policies> policy = new ArrayList<>();

    @OneToMany(mappedBy = "policies")
    private List<Payments> payment = new ArrayList<>();

    @OneToMany(mappedBy = "policies")
    private List<PSHistories> history = new ArrayList<>();

    @OneToMany(mappedBy = "policies")
    private List<Claims> claim = new ArrayList<>();
  
    @OneToMany(mappedBy = "policies")
    private List<Prediction> predictions = new ArrayList<>();

    public void update(Long policyId, BigDecimal monthlyPremium, String policyNumber,
                    String cancelReason, LocalDate canceledDate,
                    LocalDateTime createdAt, LocalDate startDate, LocalDate endDate,
                    PolicyStatus policyStatus, Policies policies, Products product,
                    List<Policies> policy, List<Payments> payment,
                    List<PSHistories> history, List<Claims> claim) {
        this.policyId = policyId;
        this.monthlyPremium = monthlyPremium;
        this.policyNumber = policyNumber;
        this.cancelReason = cancelReason;
        this.canceledDate = canceledDate;
        this.createdAt = createdAt;
        this.startDate = startDate;
        this.endDate = endDate;
        this.policyStatus = policyStatus;
        this.policies = policies;
        this.product = product;
        this.policy = policy;
        this.payment = payment;
        this.history = history;
        this.claim = claim;
    }
}
