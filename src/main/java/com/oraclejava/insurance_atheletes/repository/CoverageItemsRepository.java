package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.CoverageItems;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoverageItemsRepository extends JpaRepository<CoverageItems, Long> {
}
