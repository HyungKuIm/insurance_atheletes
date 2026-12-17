package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.entity.User;
import com.oraclejava.insurance_atheletes.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class UserController {

    /** 페이지 번호 블록 크기 (1~10, 11~20 ...) */
    private static final int PAGE_BLOCK = 10;

    private final UserService userService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        Page<User> users = userService.getUserList(page, keyword);

        int current = users.getNumber() + 1;
        int totalPages = Math.max(users.getTotalPages(), 1);
        int startPage = ((current - 1) / PAGE_BLOCK) * PAGE_BLOCK + 1;
        int endPage = Math.min(startPage + PAGE_BLOCK - 1, totalPages);

        model.addAttribute("users", users);
        model.addAttribute("currentPage", current);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
        model.addAttribute("keyword", keyword);
        return "admin/users/list";
    }

    /** 회원 상세 (선수인 경우 선수 정보·팀·종목 포함). page/keyword는 목록 복귀용 */
    @GetMapping("/{userId}")
    public String detail(@PathVariable Long userId,
                         @RequestParam(defaultValue = "1") int page,
                         @RequestParam(required = false) String keyword,
                         Model model) {
        model.addAttribute("user", userService.getUser(userId));
        model.addAttribute("athlete", userService.getAthleteByUserId(userId).orElse(null));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        return "admin/users/detail";
    }
}
