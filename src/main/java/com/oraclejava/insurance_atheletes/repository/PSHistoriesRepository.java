package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.PSHistories;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PSHistoriesRepository extends JpaRepository<PSHistories, Long> {

    /** 계약의 상태 변경 이력 (오래된 것부터) */
    List<PSHistories> findByPolicies_PolicyIdOrderByChangeAtAscHistoryIdAsc(Long policyId);
}
