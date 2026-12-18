package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.CoverageItems;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoverageItemsRepository extends JpaRepository<CoverageItems, Long> {

    /** 상품의 보장 항목 */
    List<CoverageItems> findByProduct_ProductIdOrderByCoverageId(Long productId);
}
