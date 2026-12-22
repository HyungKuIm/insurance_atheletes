package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Page<User> findByNameContainingOrEmailContaining(String name, String email, Pageable pageable);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndUserIdNot(String email, Long userId);

    // ---- 삭제 가능 여부 확인용: 회원을 참조하는 데이터 건수 (엔티티 미매핑 테이블이므로 native query) ----

    @Query(value = """
            select count(*) from insurance_policies p
              join athletes a on a.athlete_id = p.athlete_id
             where a.user_id = :userId
            """, nativeQuery = true)
    long countInsurancePolicies(@Param("userId") Long userId);

    /** injuries의 FK 컬럼명은 'athletes_id' */
    @Query(value = """
            select count(*) from injuries i
              join athletes a on a.athlete_id = i.athletes_id
             where a.user_id = :userId
            """, nativeQuery = true)
    long countInjuries(@Param("userId") Long userId);

    @Query(value = """
            select count(*) from consultations c
              join athletes a on a.athlete_id = c.athlete_id
             where a.user_id = :userId
            """, nativeQuery = true)
    long countConsultations(@Param("userId") Long userId);

    @Query(value = "select count(*) from retention_actions where manager_id = :userId", nativeQuery = true)
    long countRetentionActionsAsManager(@Param("userId") Long userId);
}
