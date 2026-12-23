package com.oraclejava.insurance_atheletes;

import com.oraclejava.insurance_atheletes.config.LoginUser;
import com.oraclejava.insurance_atheletes.dto.SessionUser;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * /admin/** 는 로그인한 관리자만 접근 가능하므로, 관리자 화면을 호출하는 MockMvc 테스트에
 * 관리자 세션을 기본 요청으로 넣는다. 사용: @Import(AdminSessionTestConfig.class)
 */
@TestConfiguration
public class AdminSessionTestConfig {

    public static final SessionUser ADMIN =
            new SessionUser(5001L, "admin@test.local", "테스트관리자", SessionUser.ROLE_ADMIN);

    @Bean
    MockMvcBuilderCustomizer adminSessionCustomizer() {
        return builder -> builder.defaultRequest(get("/").sessionAttr(LoginUser.SESSION_KEY, ADMIN));
    }
}
