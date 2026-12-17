package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {
}
