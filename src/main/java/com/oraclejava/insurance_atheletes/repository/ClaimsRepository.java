package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.ClaimStatus;
import com.oraclejava.insurance_atheletes.entity.Claims;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClaimsRepository extends JpaRepository<Claims, Long> {

    /** 계약의 보험금 청구 건수 */
    long countByPolicies_PolicyId(Long policyId);

    /** 계약의 특정 상태 청구 건수 (예: 거절) */
    long countByPolicies_PolicyIdAndClaimStatus(Long policyId, ClaimStatus status);

    /**
     * 보험금 청구 목록 검색 (최근 접수부터). 파라미터가 null이면 해당 조건은 무시.
     * keyword: 선수명 / 청구번호 / 부상명(injury_type) 부분 일치.
     * 선수는 계약을 통해 찾는다 (계약의 선수 = 부상의 선수, 데이터상 불일치 없음).
     * fetch join 은 모두 to-one 이라 페이징 안전.
     */
    @Query(value = """
            select c from Claims c
              join fetch c.policies p
              join fetch p.athlete a
              join fetch a.user u
              left join fetch a.sport s
              join fetch c.injuries i
             where (:status is null or c.claimStatus = :status)
               and (:sportId is null or s.sportId = :sportId)
               and (:keyword is null
                    or u.name like concat('%', :keyword, '%')
                    or c.claimNumber like concat('%', :keyword, '%')
                    or i.injuryType like concat('%', :keyword, '%'))
             order by c.claimDate desc, c.claimId desc
            """,
            countQuery = """
            select count(c) from Claims c
              join c.policies p
              join p.athlete a
              join a.user u
              left join a.sport s
              join c.injuries i
             where (:status is null or c.claimStatus = :status)
               and (:sportId is null or s.sportId = :sportId)
               and (:keyword is null
                    or u.name like concat('%', :keyword, '%')
                    or c.claimNumber like concat('%', :keyword, '%')
                    or i.injuryType like concat('%', :keyword, '%'))
            """)
    Page<Claims> search(@Param("status") ClaimStatus status,
                        @Param("sportId") Long sportId,
                        @Param("keyword") String keyword,
                        Pageable pageable);

    /** 청구 단건 (계약·선수·회원·종목·팀·상품·보험사·부상·보장 항목 fetch join) — 상세 화면용 */
    @Query("""
            select c from Claims c
              join fetch c.policies p
              join fetch p.athlete a
              join fetch a.user
              left join fetch a.sport
              left join fetch a.team
              join fetch p.product pr
              join fetch pr.companies
              join fetch c.injuries
              left join fetch c.items
             where c.claimId = :claimId
            """)
    java.util.Optional<Claims> findByIdWithDetails(@Param("claimId") Long claimId);

    /** 청구 행을 잠그고 조회 (심사·지급 처리의 동시 요청 방지). 트랜잭션의 첫 조회로 사용할 것 */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Claims c where c.claimId = :claimId")
    java.util.Optional<Claims> findByIdForUpdate(@Param("claimId") Long claimId);

    /** 부상으로 접수된 청구 (계약·보장 항목 fetch join, 최근 접수부터) */
    @Query("""
            select c from Claims c
              join fetch c.policies
              left join fetch c.items
             where c.injuries.injuryId = :injuryId
             order by c.claimDate desc, c.claimId desc
            """)
    List<Claims> findByInjuryId(@Param("injuryId") Long injuryId);

    /** 상태별 청구 건수 [status, count] (상단 요약용) */
    @Query("select c.claimStatus, count(c) from Claims c group by c.claimStatus")
    List<Object[]> countGroupByStatus();
}
