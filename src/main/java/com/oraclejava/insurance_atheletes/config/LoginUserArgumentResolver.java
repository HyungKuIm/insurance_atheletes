package com.oraclejava.insurance_atheletes.config;

import com.oraclejava.insurance_atheletes.dto.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Slf4j
@Component
public class LoginUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(LoginUser.class)
                && SessionUser.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public @Nullable Object resolveArgument(MethodParameter parameter, @Nullable ModelAndViewContainer mavContainer,
                                            NativeWebRequest webRequest, @Nullable WebDataBinderFactory binderFactory) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);

        if (request == null) {
            log.info("HttpServletRequest 없음");
        }

        log.info("요청 URL: {}", request.getRequestURI());

        log.info("세션 ID 전달 여부: {}",
                request.getRequestedSessionId() != null);

        log.info("유효한 세션 ID 여부: {}",
                request.isRequestedSessionIdValid());

//        HttpSession session = (request == null) ? null : request.getSession(false);
//        return (session == null) ? null : session.getAttribute(LoginUser.SESSION_KEY);
        HttpSession session = request.getSession(false);

        if (session == null) {
            log.info("세션이 존재하지 않습니다.");
            return null;
        }

        Object loginUser =
                session.getAttribute(LoginUser.SESSION_KEY);

        log.info("로그인 사용자 속성 존재 여부: {}", loginUser != null);

        return loginUser;

    }
}
