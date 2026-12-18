package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Injuries;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InjuriesRepository extends JpaRepository<Injuries, Long> {

    /** 선수의 부상 이력 (최근 부상부터) */
    @Query("""
            select i from Injuries i
             where i.athlete.athleteId = :athleteId
             order by i.injuryDate desc, i.injuryId desc
            """)
    List<Injuries> findByAthleteId(@Param("athleteId") Long athleteId);
}
