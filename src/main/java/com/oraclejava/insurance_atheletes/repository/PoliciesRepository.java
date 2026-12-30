package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Policies;
import com.oraclejava.insurance_atheletes.entity.PolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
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

    /**
     * 보험 계약 목록 검색. 파라미터가 null이면 해당 조건은 무시.
     * keyword: 계약번호 / 선수명 / 상품명 부분 일치.
     * expiringFrom·expiringTo 가 있으면 '만료 예정' (ACTIVE 이고 만료일이 그 기간 안) 만 조회.
     * 정렬은 Pageable 의 Sort 로 지정 (fetch join 은 모두 to-one 이라 페이징 안전).
     */
    @Query(value = """
            select p from Policies p
              join fetch p.athlete a
              join fetch a.user u
              left join fetch a.sport
              join fetch p.product pr
             where (:status is null or p.policyStatus = :status)
               and (:keyword is null
                    or p.policyNumber like concat('%', :keyword, '%')
                    or u.name like concat('%', :keyword, '%')
                    or pr.productName like concat('%', :keyword, '%'))
               and (:expiringFrom is null
                    or (p.policyStatus = com.oraclejava.insurance_atheletes.entity.PolicyStatus.ACTIVE
                        and p.endDate between :expiringFrom and :expiringTo))
            """,
            countQuery = """
            select count(p) from Policies p
              join p.athlete a
              join a.user u
              join p.product pr
             where (:status is null or p.policyStatus = :status)
               and (:keyword is null
                    or p.policyNumber like concat('%', :keyword, '%')
                    or u.name like concat('%', :keyword, '%')
                    or pr.productName like concat('%', :keyword, '%'))
               and (:expiringFrom is null
                    or (p.policyStatus = com.oraclejava.insurance_atheletes.entity.PolicyStatus.ACTIVE
                        and p.endDate between :expiringFrom and :expiringTo))
            """)
    Page<Policies> search(@Param("status") PolicyStatus status,
                          @Param("keyword") String keyword,
                          @Param("expiringFrom") LocalDate expiringFrom,
                          @Param("expiringTo") LocalDate expiringTo,
                          Pageable pageable);

    /** 계약 단건 (선수·회원·종목·팀·상품·보험사·이전 계약 fetch join) — 상세 화면용 */
    @Query("""
            select p from Policies p
              join fetch p.athlete a
              join fetch a.user
              left join fetch a.sport
              left join fetch a.team
              join fetch p.product pr
              join fetch pr.companies
              left join fetch p.policies
             where p.policyId = :policyId
            """)
    java.util.Optional<Policies> findByIdWithDetails(@Param("policyId") Long policyId);

    /** 이 계약을 갱신해 만든 다음 계약 (없으면 empty) */
    java.util.Optional<Policies> findFirstByPolicies_PolicyId(Long previousPolicyId);

    /** 가장 큰 계약번호 (POL-000000 고정 폭이라 문자열 max 가 곧 숫자 max) */
    @Query("select max(p.policyNumber) from Policies p")
    String findMaxPolicyNumber();

    /** 상태별 계약 건수 [status, count] (상단 요약용) */
    @Query("select p.policyStatus, count(p) from Policies p group by p.policyStatus")
    List<Object[]> countGroupByStatus();

    /** 만료 예정 건수 (ACTIVE 이고 만료일이 기간 안) */
    @Query("""
            select count(p) from Policies p
             where p.policyStatus = com.oraclejava.insurance_atheletes.entity.PolicyStatus.ACTIVE
               and p.endDate between :from and :to
            """)
    long countExpiring(@Param("from") LocalDate from, @Param("to") LocalDate to);


    @Query("""
        select case when count(p) > 0 
                    then true else false end
        from Policies p
        where p.athlete.athleteId = :athleteId
          and p.product.productId = :productId
          and p.policyStatus in (
              com.oraclejava.insurance_atheletes.entity.PolicyStatus.PENDING,
              com.oraclejava.insurance_atheletes.entity.PolicyStatus.ACTIVE,
              com.oraclejava.insurance_atheletes.entity.PolicyStatus.OVERDUE    
              )                    
          and p.startDate <= :endDate
          and p.endDate >= :startDate            
    """)
    boolean existsOverlappingPolicy(
            @Param("athleteId") Long athleteId,
            @Param("productId") Long productId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
