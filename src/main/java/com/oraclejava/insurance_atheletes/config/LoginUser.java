package com.oraclejava.insurance_atheletes.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 컨트롤러 파라미터에 붙이면 세션의 로그인 사용자(SessionUser)가 주입된다. 미로그인이면 null.
 * 예: public String page(@LoginUser SessionUser loginUser)
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginUser {
    String SESSION_KEY = "loginUser";
}
