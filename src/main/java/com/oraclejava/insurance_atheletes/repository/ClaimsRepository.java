package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.ClaimStatus;
import com.oraclejava.insurance_atheletes.entity.Claims;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimsRepository extends JpaRepository<Claims, Long> {

    /** 계약의 보험금 청구 건수 */
    long countByPolicies_PolicyId(Long policyId);

    /** 계약의 특정 상태 청구 건수 (예: 거절) */
    long countByPolicies_PolicyIdAndClaimStatus(Long policyId, ClaimStatus status);
}
