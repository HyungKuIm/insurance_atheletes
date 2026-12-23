package com.oraclejava.insurance_atheletes.exception;

/** 이메일/비밀번호 불일치 또는 로그인할 수 없는 상태의 계정 */
public class LoginFailedException extends RuntimeException {
    public LoginFailedException(String message) {
        super(message);
    }
}
