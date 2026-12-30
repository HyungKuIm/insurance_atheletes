package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Payments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payments, Long> {

    /** 선수의 누적 납입 보험료 (실제 납부된 건: PAID + LATE, 즉 paid_at 이 있는 건) */
    @Query("""
            select coalesce(sum(pm.paymentAmount), 0) from Payments pm
             where pm.policies.athlete.athleteId = :athleteId
               and pm.paidAt is not null
            """)
    BigDecimal sumPaidPremiumByAthleteId(@Param("athleteId") Long athleteId);

    /** 계약의 보험료 납부 내역 (최근 납기부터) */
    java.util.List<Payments> findByPolicies_PolicyIdOrderByDueDateDescPaymentIdDesc(Long policyId);

    // 1회차 보험료 조회
    Optional<Payments> findFirstByPolicies_PolicyIdOrderByDueDateAscPaymentIdAsc(
            Long policyId
    );


}
