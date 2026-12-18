package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Hospitals;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalsRepository extends JpaRepository<Hospitals, Long> {
}
