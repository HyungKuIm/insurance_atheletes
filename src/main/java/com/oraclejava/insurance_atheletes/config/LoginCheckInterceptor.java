package com.oraclejava.insurance_atheletes.config;

import com.oraclejava.insurance_atheletes.dto.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.support.RequestContextUtils;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * /admin/** 접근 검사.
 * - 미로그인: /login?redirectURL=(원래 요청 경로)로 이동
 * - 로그인했지만 관리자가 아님: alert 메시지를 flash로 넘기고 /login으로 이동
 */
@Component
public class LoginCheckInterceptor implements HandlerInterceptor {

    static final String ADMIN_ONLY_MESSAGE = "관리자만 접근할 수 있습니다. 관리자 계정으로 로그인해 주세요.";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        Object attr = (session == null) ? null : session.getAttribute(LoginUser.SESSION_KEY);

        if (!(attr instanceof SessionUser loginUser)) {
            response.sendRedirect(loginUrl(request, redirectTarget(request)));
            return false;
        }

        if (!loginUser.isAdmin()) {
            FlashMap flashMap = RequestContextUtils.getOutputFlashMap(request);
            flashMap.put("alertMessage", ADMIN_ONLY_MESSAGE);
            RequestContextUtils.saveOutputFlashMap("/login", request, response);
            response.sendRedirect(loginUrl(request, null));
            return false;
        }

        return true;
    }

    /** 원래 요청 경로 (GET이면 쿼리스트링 포함, POST 등은 다시 보낼 수 없으므로 경로만) */
    private static String redirectTarget(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        if ("GET".equalsIgnoreCase(request.getMethod()) && query != null) {
            uri += "?" + query;
        }
        return uri;
    }

    private static String loginUrl(HttpServletRequest request, String redirectURL) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath(request.getContextPath() + "/login");
        if (redirectURL != null) {
            builder.queryParam("redirectURL", "{redirectURL}");
            return builder.encode().buildAndExpand(redirectURL).toUriString();
        }
        return builder.toUriString();
    }
}
