package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Policies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PoliciesRepository extends JpaRepository<Policies, Long> {

    /** 선수의 보험 계약 목록 (상품·보험사 fetch join, 최근 계약부터) */
    @Query("""
            select p from Policies p
              join fetch p.product pr
              join fetch pr.companies
             where p.athlete.athleteId = :athleteId
             order by p.startDate desc, p.policyId desc
            """)
    List<Policies> findByAthleteIdWithProduct(@Param("athleteId") Long athleteId);
}
