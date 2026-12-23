package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.SessionUser;

public interface AuthService {

    /**
     * 이메일·비밀번호를 확인하고 최근 로그인 시각을 기록한다.
     * @throws com.oraclejava.insurance_atheletes.exception.LoginFailedException 인증 실패 시
     */
    SessionUser login(String email, String rawPassword);
}
