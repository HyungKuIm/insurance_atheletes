package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {

    /** 팀 선택 목록용 (종목을 함께 fetch join, 종목·팀명 순) */
    @Query("select t from Team t join fetch t.sport s order by s.sportId, t.teamName")
    List<Team> findAllWithSport();
}
