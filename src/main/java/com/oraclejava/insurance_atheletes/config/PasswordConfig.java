package com.oraclejava.insurance_atheletes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 비밀번호 해시용 인코더. 기존 users.password가 BCrypt이므로 동일 방식 사용.
 * 추후 Spring Security 도입 시 이 빈을 그대로 로그인 검증에 쓸 수 있다.
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
