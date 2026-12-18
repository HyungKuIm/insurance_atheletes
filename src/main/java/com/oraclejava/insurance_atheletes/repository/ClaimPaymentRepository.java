package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.ClaimPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimPaymentRepository extends JpaRepository<ClaimPayment, Long> {
}
