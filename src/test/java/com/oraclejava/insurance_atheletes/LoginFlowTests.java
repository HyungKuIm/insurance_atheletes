package com.oraclejava.insurance_atheletes;

import com.oraclejava.insurance_atheletes.config.LoginUser;
import com.oraclejava.insurance_atheletes.controller.LoginController;
import com.oraclejava.insurance_atheletes.controller.UserController;
import com.oraclejava.insurance_atheletes.dto.SessionUser;
import com.oraclejava.insurance_atheletes.exception.LoginFailedException;
import com.oraclejava.insurance_atheletes.service.AuthService;
import com.oraclejava.insurance_atheletes.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 로그인 처리 (prompts/01.로그인처리.prompt.md). DB 없이 AuthService를 목으로 대체. */
@WebMvcTest(controllers = {LoginController.class, UserController.class})
class LoginFlowTests {

    static final SessionUser ADMIN = new SessionUser(5001L, "admin@test.local", "관리자", SessionUser.ROLE_ADMIN);
    static final SessionUser USER = new SessionUser(1L, "user@test.local", "회원", SessionUser.ROLE_USER);

    @Autowired MockMvc mvc;
    @MockitoBean AuthService authService;
    @MockitoBean UserService userService;

    @Test
    void adminGoesToAdminAndSessionIsIssued() throws Exception {
        given(authService.login("admin@test.local", "pw")).willReturn(ADMIN);

        MvcResult result = mvc.perform(post("/login").param("email", "admin@test.local").param("password", "pw"))
                .andExpect(redirectedUrl("/admin"))
                .andReturn();
        assertThat(result.getRequest().getSession().getAttribute(LoginUser.SESSION_KEY)).isEqualTo(ADMIN);
    }

    @Test
    void userGoesToHome() throws Exception {
        given(authService.login("user@test.local", "pw")).willReturn(USER);

        mvc.perform(post("/login").param("email", "user@test.local").param("password", "pw"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void redirectUrlWinsOverRoleDefault() throws Exception {
        given(authService.login("admin@test.local", "pw")).willReturn(ADMIN);

        mvc.perform(post("/login").param("email", "admin@test.local").param("password", "pw")
                        .param("redirectURL", "/admin/claims?status=PAID"))
                .andExpect(redirectedUrl("/admin/claims?status=PAID"));
    }

    @Test
    void externalRedirectUrlIsIgnored() throws Exception {
        given(authService.login("user@test.local", "pw")).willReturn(USER);

        mvc.perform(post("/login").param("email", "user@test.local").param("password", "pw")
                        .param("redirectURL", "//evil.example.com"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void badCredentialsShowFormAgain() throws Exception {
        given(authService.login("user@test.local", "wrong"))
                .willThrow(new LoginFailedException("이메일 또는 비밀번호가 올바르지 않습니다."));

        mvc.perform(post("/login").param("email", "user@test.local").param("password", "wrong"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeHasErrors("form"))
                .andExpect(request().sessionAttributeDoesNotExist(LoginUser.SESSION_KEY));
    }

    @Test
    void blankInputIsValidated() throws Exception {
        mvc.perform(post("/login").param("email", "").param("password", ""))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "email", "password"));
    }

    @Test
    void anonymousAdminAccessGoesToLoginWithRedirectUrl() throws Exception {
        mvc.perform(get("/admin/users?keyword=kim&page=2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?redirectURL=%2Fadmin%2Fusers%3Fkeyword%3Dkim%26page%3D2"));
    }

    @Test
    void normalUserOnAdminGetsAlertAndLogin() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(LoginUser.SESSION_KEY, USER);

        mvc.perform(get("/admin/users").session(session))
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("alertMessage", org.hamcrest.Matchers.containsString("관리자만")));
    }

    @Test
    void loginPageShowsAlertMessage() throws Exception {
        mvc.perform(get("/login").flashAttr("alertMessage", "관리자만 접근할 수 있습니다."))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("alert(")));
    }

    @Test
    void logoutInvalidatesSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(LoginUser.SESSION_KEY, ADMIN);

        mvc.perform(post("/logout").session(session))
                .andExpect(redirectedUrl("/login"));
        assertThat(session.isInvalid()).isTrue();
    }
}
