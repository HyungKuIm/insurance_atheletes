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

    // ===== 관리자 화면 (계약 상세) 에서 쓰는 도메인 메서드 =====

    /** 신규 계약 생성 */
    public static Policies subscribeOf(
            Athlete athelete,
            String policyNumber,
            Products product,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal monthlyPremium
    ) {
        Policies policy = new Policies();

        policy.athlete = athelete;
        policy.policyNumber = policyNumber;
        policy.product = product;
        policy.startDate = startDate;
        policy.endDate = endDate;
        policy.monthlyPremium = monthlyPremium;
        policy.policyStatus = PolicyStatus.ACTIVE; // 가입심사는 회원가입시 진행함으로

        policy.policies = null;  // 신규 계약이므로 이전 계약 없음
        policy.createdAt = LocalDateTime.now();
        return policy;
    }

    /** 갱신 계약 생성: 같은 선수·상품, 이전 계약 연결, 상태 ACTIVE */
    public static Policies renewOf(Policies previous, String policyNumber, Products product,
                                   LocalDate startDate, LocalDate endDate, BigDecimal monthlyPremium) {
        Policies p = new Policies();
        p.athlete = previous.athlete;
        p.product = product;
        p.policies = previous;
        p.policyNumber = policyNumber;
        p.startDate = startDate;
        p.endDate = endDate;
        p.monthlyPremium = monthlyPremium;
        p.policyStatus = PolicyStatus.ACTIVE;
        p.createdAt = LocalDateTime.now();
        return p;
    }

    /** 계약 정보 수정 (상품·월 보험료·기간) */
    public void updateTerms(Products product, BigDecimal monthlyPremium, LocalDate startDate, LocalDate endDate) {
        this.product = product;
        this.monthlyPremium = monthlyPremium;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /** 상태 변경 (이력 기록은 서비스에서) */
    public void changeStatus(PolicyStatus status) {
        this.policyStatus = status;
    }

    /** 계약 해지 */
    public void cancel(LocalDate canceledDate, String cancelReason) {
        this.policyStatus = PolicyStatus.CANCELED;
        this.canceledDate = canceledDate;
        this.cancelReason = cancelReason;
    }

    /** 이전(갱신 전) 계약 — 필드명 'policies' 가 의미를 드러내지 않아 별칭 제공 */
    public Policies getPreviousPolicy() {
        return policies;
    }
}
