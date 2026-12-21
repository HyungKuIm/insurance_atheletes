package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.RehabilitationRecords;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RehabilitationRecordsRepository extends JpaRepository<RehabilitationRecords, Long> {

    /** 선수의 모든 재활 기록 (병원 fetch join, 최근 치료부터) — 부상별로 묶어서 사용 */
    @Query("""
            select r from RehabilitationRecords r
              left join fetch r.hospital
             where r.injuries.athlete.athleteId = :athleteId
             order by r.treatmentDate desc, r.rehabilitationId desc
            """)
    List<RehabilitationRecords> findByAthleteId(@Param("athleteId") Long athleteId);

    /** 부상 1건의 재활 기록 (병원 fetch join, 최근 치료부터) */
    @Query("""
            select r from RehabilitationRecords r
              left join fetch r.hospital
             where r.injuries.injuryId = :injuryId
             order by r.treatmentDate desc, r.rehabilitationId desc
            """)
    List<RehabilitationRecords> findByInjuryId(@Param("injuryId") Long injuryId);

    /** 부상에 속한 재활 기록 1건 (다른 부상의 기록 ID로 접근하는 것을 막기 위해 injuryId 함께 확인) */
    Optional<RehabilitationRecords> findByRehabilitationIdAndInjuries_InjuryId(Long rehabilitationId, Long injuryId);

    /** 여러 부상의 재활 기록 (최근 치료부터) — 목록 화면에서 부상별로 묶어서 사용 */
    @Query("""
            select r from RehabilitationRecords r
             where r.injuries.injuryId in :injuryIds
             order by r.treatmentDate desc, r.rehabilitationId desc
            """)
    List<RehabilitationRecords> findByInjuryIds(@Param("injuryIds") List<Long> injuryIds);
}
