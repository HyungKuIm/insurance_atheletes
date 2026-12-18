package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Companies;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompaniesRepository extends JpaRepository<Companies, Long> {
}
