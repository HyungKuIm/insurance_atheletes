package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Consultation;
import com.oraclejava.insurance_atheletes.entity.ConsultationStatus;
import com.oraclejava.insurance_atheletes.entity.ConsultationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    /**
     * 고객 상담 목록 검색 (최근 상담부터). 파라미터가 null이면 해당 조건은 무시.
     * keyword: 고객명(회원 이름) 또는 계약번호 부분 일치.
     * 선수·회원·종목·계약은 모두 ManyToOne 이라 fetch join 해도 페이징에 문제 없음.
     */
    @Query(value = """
            select c from Consultation c
              join fetch c.athlete a
              join fetch a.user u
              left join fetch a.sport
              left join fetch c.policies p
             where (:type is null or c.consultationType = :type)
               and (:status is null or c.consultationStatus = :status)
               and (:keyword is null
                    or u.name like concat('%', :keyword, '%')
                    or p.policyNumber like concat('%', :keyword, '%'))
             order by c.consultationDate desc, c.consultationId desc
            """,
            countQuery = """
            select count(c) from Consultation c
              join c.athlete a
              join a.user u
              left join c.policies p
             where (:type is null or c.consultationType = :type)
               and (:status is null or c.consultationStatus = :status)
               and (:keyword is null
                    or u.name like concat('%', :keyword, '%')
                    or p.policyNumber like concat('%', :keyword, '%'))
            """)
    Page<Consultation> search(@Param("type") ConsultationType type,
                              @Param("status") ConsultationStatus status,
                              @Param("keyword") String keyword,
                              Pageable pageable);

    /** 상담 단건 (고객·회원·종목·팀·계약·상품·보험사 fetch join) — 상세 화면용 */
    @Query("""
            select c from Consultation c
              join fetch c.athlete a
              join fetch a.user
              left join fetch a.sport
              left join fetch a.team
              left join fetch c.policies p
              left join fetch p.product pr
              left join fetch pr.companies
             where c.consultationId = :consultationId
            """)
    Optional<Consultation> findByIdWithDetails(@Param("consultationId") Long consultationId);

    /** 선수의 전체 상담 이력 (계약 fetch join, 최근 상담부터) — 선수당 최대 수 건 */
    @Query("""
            select c from Consultation c
              left join fetch c.policies
             where c.athlete.athleteId = :athleteId
             order by c.consultationDate desc, c.consultationId desc
            """)
    List<Consultation> findByAthleteId(@Param("athleteId") Long athleteId);

    /** 계약에 대한 특정 유형 상담 건수 (예: 불만) */
    long countByPolicies_PolicyIdAndConsultationType(Long policyId, ConsultationType type);

    /** 상태별 상담 건수 [status, count] (상단 요약용) */
    @Query("select c.consultationStatus, count(c) from Consultation c group by c.consultationStatus")
    List<Object[]> countGroupByStatus();
}
