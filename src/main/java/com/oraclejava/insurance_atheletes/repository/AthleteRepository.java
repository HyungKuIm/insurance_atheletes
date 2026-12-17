package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Athlete;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AthleteRepository extends JpaRepository<Athlete, Long> {

    /** 회원 ID로 선수 정보 조회 (팀·종목을 함께 fetch join) */
    @Query("""
            select a from Athlete a
              left join fetch a.team
              left join fetch a.sport
             where a.user.userId = :userId
            """)
    Optional<Athlete> findByUserIdWithTeamAndSport(@Param("userId") Long userId);
}
