package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "insurance_claims")
@Entity
@Data
public class Claims {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long claimId;
    private Long policyId;
    private Long injuryId;
    private Long coverageId;
    private String claimNumber;
    private LocalDateTime claimDate;
    private BigDecimal claimAmount;
    private BigDecimal approvedAmount;
    @Enumerated(EnumType.STRING)
    private ClaimStatus claimStatus;
    private LocalDateTime processedAt;
    private String rejectReason;

    @ManyToOne
    private Injuries injuries;
    @ManyToOne
    private CoverageItems items;
    @ManyToOne
    private Policies policies;
    @OneToMany(mappedBy = "claims")
    private List<ClaimPayment> claimPay = new ArrayList<>();
}
