package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.User;

import java.io.Serializable;

/**
 * 세션에 저장하는 로그인 사용자 정보 (LoginUser.SESSION_KEY).
 * 엔티티 대신 필요한 값만 담은 불변 객체를 둔다 (지연 로딩·직렬화 문제 방지).
 */
public record SessionUser(Long userId, String email, String name, String role, Long athleteId) implements Serializable {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_USER = "ROLE_USER";

    public static SessionUser from(User user) {

        Long athleteId = user.getAthletes()
                .stream()
                .findFirst()
                .map(Athlete::getAthleteId)
                .orElse(null);

        return new SessionUser(user.getUserId(), user.getEmail(), user.getName(), user.getRole(),
                athleteId);
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}
