package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.config.LoginUser;
import com.oraclejava.insurance_atheletes.dto.LoginRequest;
import com.oraclejava.insurance_atheletes.dto.SessionUser;
import com.oraclejava.insurance_atheletes.exception.LoginFailedException;
import com.oraclejava.insurance_atheletes.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginForm(@ModelAttribute("form") LoginRequest form,
                            @RequestParam(required = false) String redirectURL,
                            Model model) {
        model.addAttribute("redirectURL", safeRedirect(redirectURL));
        return "login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("form") LoginRequest form,
                        BindingResult bindingResult,
                        @RequestParam(required = false) String redirectURL,
                        HttpServletRequest request,
                        Model model) {
        String target = safeRedirect(redirectURL);
        model.addAttribute("redirectURL", target);

        if (bindingResult.hasErrors()) {
            form.setPassword(null);
            return "login";
        }

        SessionUser loginUser;
        try {
            loginUser = authService.login(form.getEmail(), form.getPassword());
        } catch (LoginFailedException e) {
            bindingResult.reject("loginFailed", e.getMessage());
            form.setPassword(null);
            return "login";
        }

        // 세션 고정 공격 방지: 기존 세션을 버리고 새로 발급
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        request.getSession(true).setAttribute(LoginUser.SESSION_KEY, loginUser);

        if (target != null) {
            return "redirect:" + target;
        }
        return loginUser.isAdmin() ? "redirect:/admin" : "redirect:/";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirectAttributes.addFlashAttribute("message", "로그아웃되었습니다.");
        return "redirect:/login";
    }

    /** 오픈 리다이렉트 방지: 같은 사이트 내부 경로("/..."로 시작, "//"·"\" 불가)만 허용 */
    static String safeRedirect(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        if (!url.startsWith("/") || url.startsWith("//") || url.contains("\\")
                || url.contains("\r") || url.contains("\n")) {
            return null;
        }
        return url;
    }
}
