package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.dto.UserUpdateForm;
import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.AthleteStatus;
import com.oraclejava.insurance_atheletes.entity.User;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

    /** 회원 정보 수정 폼 */
    @GetMapping("/{userId}/edit")
    public String editForm(@PathVariable Long userId,
                           @RequestParam(defaultValue = "1") int page,
                           @RequestParam(required = false) String keyword,
                           Model model) {
        User user = userService.getUser(userId);
        Athlete athlete = userService.getAthleteByUserId(userId).orElse(null);
        model.addAttribute("form", UserUpdateForm.from(user, athlete));
        addEditFormAttributes(model, user, athlete != null, page, keyword);
        return "admin/users/edit";
    }

    /** 회원 정보 수정 처리 → 성공 시 상세 화면으로 이동 (PRG) */
    @PostMapping("/{userId}/edit")
    public String edit(@PathVariable Long userId,
                       @Valid @ModelAttribute("form") UserUpdateForm form,
                       BindingResult bindingResult,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(required = false) String keyword,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                userService.updateUser(userId, form);

                redirectAttributes.addAttribute("userId", userId);
                redirectAttributes.addAttribute("page", page);
                if (keyword != null) {
                    redirectAttributes.addAttribute("keyword", keyword);
                }
                redirectAttributes.addFlashAttribute("message", "회원 정보가 수정되었습니다.");
                return "redirect:/admin/users/{userId}";
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }

        User user = userService.getUser(userId);
        boolean isAthlete = userService.getAthleteByUserId(userId).isPresent();
        addEditFormAttributes(model, user, isAthlete, page, keyword);
        return "admin/users/edit";
    }

    private void addEditFormAttributes(Model model, User user, boolean isAthlete, int page, String keyword) {
        model.addAttribute("user", user);
        model.addAttribute("isAthlete", isAthlete);
        model.addAttribute("roles", UserUpdateForm.ROLES);
        model.addAttribute("userStatuses", UserUpdateForm.USER_STATUSES);
        if (isAthlete) {
            model.addAttribute("sports", userService.getSports());
            model.addAttribute("teams", userService.getTeams());
            model.addAttribute("athleteStatuses", AthleteStatus.values());
        }
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
    }
}
