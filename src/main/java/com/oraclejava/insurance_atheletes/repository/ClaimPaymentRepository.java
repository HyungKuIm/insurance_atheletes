package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.ClaimPayment;
import com.oraclejava.insurance_atheletes.entity.ClaimPaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface ClaimPaymentRepository extends JpaRepository<ClaimPayment, Long> {

    /** 선수의 누적 보험금 지급액 (claim_payments 중 지급 완료 건) */
    @Query("""
            select coalesce(sum(cp.paymentAmount), 0) from ClaimPayment cp
             where cp.claims.policies.athlete.athleteId = :athleteId
               and cp.paymentStatus = :status
            """)
    BigDecimal sumPaidByAthleteId(@Param("athleteId") Long athleteId,
                                  @Param("status") ClaimPaymentStatus status);

    default BigDecimal sumPaidByAthleteId(Long athleteId) {
        return sumPaidByAthleteId(athleteId, ClaimPaymentStatus.PAID);
    }

    /** 청구의 보험금 지급 내역 (최근부터) */
    java.util.List<ClaimPayment> findByClaims_ClaimIdOrderByPaymentDateDescClaimPaymentIdDesc(Long claimId);
}
