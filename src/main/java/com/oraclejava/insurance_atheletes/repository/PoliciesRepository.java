package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Policies;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PoliciesRepository extends JpaRepository<Policies, Long> {
}
