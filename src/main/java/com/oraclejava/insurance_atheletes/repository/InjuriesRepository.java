package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.AccidentStatus;
import com.oraclejava.insurance_atheletes.entity.Injuries;
import com.oraclejava.insurance_atheletes.entity.InjuryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InjuriesRepository extends JpaRepository<Injuries, Long> {

    /** 선수의 부상 이력 (최근 부상부터) */
    @Query("""
            select i from Injuries i
             where i.athlete.athleteId = :athleteId
             order by i.injuryDate desc, i.injuryId desc
            """)
    List<Injuries> findByAthleteId(@Param("athleteId") Long athleteId);

    /**
     * 부상 목록 검색 (최근 부상부터). 파라미터가 null이면 해당 조건은 무시.
     * keyword: 선수명 / 부상명 / 부위 / 진단 코드 부분 일치. fetch join 은 모두 to-one 이라 페이징 안전.
     */
    @Query(value = """
            select i from Injuries i
              join fetch i.athlete a
              join fetch a.user u
              left join fetch a.sport s
             where (:status is null or i.injuryStatus = :status)
               and (:accidentType is null or i.accidentType = :accidentType)
               and (:sportId is null or s.sportId = :sportId)
               and (:keyword is null
                    or u.name like concat('%', :keyword, '%')
                    or i.injuryType like concat('%', :keyword, '%')
                    or i.body_part like concat('%', :keyword, '%')
                    or i.diagnosisCode like concat('%', :keyword, '%'))
             order by i.injuryDate desc, i.injuryId desc
            """,
            countQuery = """
            select count(i) from Injuries i
              join i.athlete a
              join a.user u
              left join a.sport s
             where (:status is null or i.injuryStatus = :status)
               and (:accidentType is null or i.accidentType = :accidentType)
               and (:sportId is null or s.sportId = :sportId)
               and (:keyword is null
                    or u.name like concat('%', :keyword, '%')
                    or i.injuryType like concat('%', :keyword, '%')
                    or i.body_part like concat('%', :keyword, '%')
                    or i.diagnosisCode like concat('%', :keyword, '%'))
            """)
    Page<Injuries> search(@Param("status") InjuryStatus status,
                          @Param("accidentType") AccidentStatus accidentType,
                          @Param("sportId") Long sportId,
                          @Param("keyword") String keyword,
                          Pageable pageable);

    /** 부상 단건 (선수·회원·종목·팀 fetch join) — 상세 화면용 */
    @Query("""
            select i from Injuries i
              join fetch i.athlete a
              join fetch a.user
              left join fetch a.sport
              left join fetch a.team
             where i.injuryId = :injuryId
            """)
    Optional<Injuries> findByIdWithAthlete(@Param("injuryId") Long injuryId);

    /** 상태별 부상 건수 [status, count] (상단 요약용) */
    @Query("select i.injuryStatus, count(i) from Injuries i group by i.injuryStatus")
    List<Object[]> countGroupByStatus();
}
