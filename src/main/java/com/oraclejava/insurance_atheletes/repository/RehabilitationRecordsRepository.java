package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.RehabilitationRecords;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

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
}
