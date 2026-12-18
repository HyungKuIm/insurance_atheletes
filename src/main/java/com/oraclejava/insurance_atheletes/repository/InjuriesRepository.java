package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Injuries;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InjuriesRepository extends JpaRepository<Injuries, Long> {
}
