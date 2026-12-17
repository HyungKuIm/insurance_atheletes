package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Page<User> findByNameContainingOrEmailContaining(String name, String email, Pageable pageable);

    boolean existsByEmailAndUserIdNot(String email, Long userId);
}
