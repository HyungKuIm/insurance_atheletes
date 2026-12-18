package com.oraclejava.insurance_atheletes.entity;


import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "insurance_policies")
@Entity
@Data
public class Policies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long policyId;
    private Long athleteId;
    private Long productId;
    private Long previousPolicyId;
    private String policyNumber;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal monthlyPremium;
    @Enumerated(EnumType.STRING)
    private PolicyStatus policyStatus;
    private LocalDateTime canceledDate;
    private String cancelReason;
    private LocalDateTime createdAt;

    @ManyToOne
    private Policies policies;
    @ManyToOne
    private Products product;
    @OneToMany(mappedBy = "policies")
    private List<Policies> policy = new ArrayList<>();
    @OneToMany(mappedBy = "policies")
    private List<Payments> payment = new ArrayList<>();
    @OneToMany(mappedBy = "policies")
    private List<PSHistories> history = new ArrayList<>();
    @OneToMany(mappedBy = "policies")
    private List<Claims> claim = new ArrayList<>();
}
