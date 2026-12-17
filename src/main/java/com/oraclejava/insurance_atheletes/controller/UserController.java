package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.dto.UserCreateForm;
import com.oraclejava.insurance_atheletes.dto.UserUpdateForm;
import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.AthleteStatus;
import com.oraclejava.insurance_atheletes.entity.User;
import com.oraclejava.insurance_atheletes.exception.DeleteNotAllowedException;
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
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Optional;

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

        // 마지막 페이지의 회원을 삭제한 경우 등, 범위를 벗어난 페이지는 마지막 페이지로 이동
        if (users.isEmpty() && page > 1 && users.getTotalPages() > 0) {
            return "redirect:" + UriComponentsBuilder.fromPath("/admin/users")
                    .queryParam("page", users.getTotalPages())
                    .queryParamIfPresent("keyword", Optional.ofNullable(keyword))
                    .encode().toUriString();
        }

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

    /** 회원 등록 폼 */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", UserCreateForm.empty());
        addFormOptions(model, true);
        return "admin/users/new";
    }

    /** 회원 등록 처리 → 성공 시 등록된 회원의 상세 화면으로 이동 */
    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") UserCreateForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                Long userId = userService.createUser(form);
                redirectAttributes.addAttribute("userId", userId);
                redirectAttributes.addFlashAttribute("message", "회원이 등록되었습니다.");
                return "redirect:/admin/users/{userId}";
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }
        // 비밀번호는 다시 채워 보내지 않는다
        form.setPassword(null);
        form.setPasswordConfirm(null);
        addFormOptions(model, true);
        return "admin/users/new";
    }

    /** 회원 상세 (선수인 경우 선수 정보·팀·종목 포함). page/keyword는 목록 복귀용 */
    @GetMapping("/{userId}")
    public String detail(@PathVariable Long userId,
                         @RequestParam(defaultValue = "1") int page,
                         @RequestParam(required = false) String keyword,
                         Model model) {
        model.addAttribute("user", userService.getUser(userId));
        model.addAttribute("athlete", userService.getAthleteByUserId(userId).orElse(null));
        model.addAttribute("deleteBlockers", userService.getDeleteBlockers(userId));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        return "admin/users/detail";
    }

    /** 회원 삭제 → 성공 시 목록, 연관 데이터가 있으면 상세 화면에 오류 표시 */
    @PostMapping("/{userId}/delete")
    public String delete(@PathVariable Long userId,
                         @RequestParam(defaultValue = "1") int page,
                         @RequestParam(required = false) String keyword,
                         RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("page", page);
        if (keyword != null) {
            redirectAttributes.addAttribute("keyword", keyword);
        }
        try {
            userService.deleteUser(userId);
            redirectAttributes.addFlashAttribute("message", "회원(#" + userId + ")이 삭제되었습니다.");
            return "redirect:/admin/users";
        } catch (DeleteNotAllowedException e) {
            redirectAttributes.addAttribute("userId", userId);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/users/{userId}";
        }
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
        addFormOptions(model, isAthlete);
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
    }

    /** 등록·수정 폼의 선택 목록 */
    private void addFormOptions(Model model, boolean withAthleteOptions) {
        model.addAttribute("roles", UserUpdateForm.ROLES);
        model.addAttribute("userStatuses", UserUpdateForm.USER_STATUSES);
        if (withAthleteOptions) {
            model.addAttribute("sports", userService.getSports());
            model.addAttribute("teams", userService.getTeams());
            model.addAttribute("athleteStatuses", AthleteStatus.values());
        }
    }
}
