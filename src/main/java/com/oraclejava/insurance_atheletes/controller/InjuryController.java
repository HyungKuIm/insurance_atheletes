package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.dto.AthleteDetailView.InjuryHistory;
import com.oraclejava.insurance_atheletes.dto.InjurySearchCondition;
import com.oraclejava.insurance_atheletes.dto.PageNav;
import com.oraclejava.insurance_atheletes.dto.RehabilitationForm;
import com.oraclejava.insurance_atheletes.entity.AccidentStatus;
import com.oraclejava.insurance_atheletes.config.CodeLabels;
import com.oraclejava.insurance_atheletes.entity.Injuries;
import com.oraclejava.insurance_atheletes.entity.InjuryStatus;
import com.oraclejava.insurance_atheletes.entity.RehabilitationStatus;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.service.InjuryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/injuries")
@RequiredArgsConstructor
public class InjuryController {

    private final InjuryService injuryService;
    private final CodeLabels codeLabels;

    /**
     * 부상/재활 목록. 검색 조건: status, accidentType, sportId, keyword(선수명·부상명·부위·진단 코드), page.
     * 잘못된 조건 값은 BindingResult로 받아 무시한다.
     */
    @GetMapping
    public String list(@ModelAttribute("cond") InjurySearchCondition cond,
                       BindingResult bindingResult,
                       HttpServletRequest request,
                       Model model) {
        Page<InjuryHistory> injuries = injuryService.searchInjuries(cond);
        PageNav nav = PageNav.of(injuries, request);

        if (PageNav.isOutOfRange(injuries, cond.getPage())) {
            return "redirect:" + nav.url(injuries.getTotalPages());
        }

        model.addAttribute("injuries", injuries);
        model.addAttribute("nav", nav);
        model.addAttribute("summary", injuryService.getStatusSummary());
        model.addAttribute("statuses", InjuryStatus.values());
        model.addAttribute("accidentTypes", AccidentStatus.values());
        model.addAttribute("sports", injuryService.getSports());
        return "admin/injuries/list";
    }

    /** 부상/재활 상세. 목록 검색 조건(cond)은 복귀용. */
    @GetMapping("/{injuryId}")
    public String detail(@PathVariable Long injuryId,
                         @ModelAttribute("cond") InjurySearchCondition cond,
                         BindingResult bindingResult,
                         Model model) {
        model.addAttribute("d", injuryService.getInjuryDetail(injuryId));
        model.addAttribute("statuses", InjuryStatus.values());
        return "admin/injuries/detail";
    }

    /** 부상 상태 변경. 파라미터명이 newStatus 인 이유: status 는 목록 검색 조건(cond)이 사용 */
    @PostMapping("/{injuryId}/status")
    public String changeStatus(@PathVariable Long injuryId,
                               @RequestParam(required = false) InjuryStatus newStatus,
                               @ModelAttribute("cond") InjurySearchCondition cond,
                               BindingResult bindingResult,
                               RedirectAttributes ra) {
        try {
            injuryService.changeStatus(injuryId, newStatus);
            ra.addFlashAttribute("message", "부상 상태를 '" + codeLabels.injuryStatus(newStatus) + "'(으)로 변경했습니다.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", "부상 상태 변경 실패: " + e.getMessage());
        }
        return redirectToDetail(injuryId, cond, ra);
    }

    // ===================== 재활 기록 =====================

    /** 재활 기록 등록 폼 */
    @GetMapping("/{injuryId}/rehabilitations/new")
    public String createRehabilitationForm(@PathVariable Long injuryId,
                                           @ModelAttribute("cond") InjurySearchCondition cond,
                                           BindingResult bindingResult,
                                           Model model) {
        InjuryHistory history = injuryService.getInjuryDetail(injuryId).history();
        model.addAttribute("form", RehabilitationForm.forNew(history));
        return rehabilitationForm(model, history.injury(), null);
    }

    /** 재활 기록 등록 처리 → 부상 상세 */
    @PostMapping("/{injuryId}/rehabilitations/new")
    public String createRehabilitation(@PathVariable Long injuryId,
                                       @Valid @ModelAttribute("form") RehabilitationForm form,
                                       BindingResult bindingResult,
                                       @ModelAttribute("cond") InjurySearchCondition cond,
                                       BindingResult condBindingResult,
                                       Model model,
                                       RedirectAttributes ra) {
        if (!bindingResult.hasErrors()) {
            try {
                injuryService.createRehabilitation(injuryId, form);
                ra.addFlashAttribute("message", "재활 기록이 등록되었습니다.");
                return redirectToDetail(injuryId, cond, ra);
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }
        return rehabilitationForm(model, injuryService.getInjuryDetail(injuryId).history().injury(), null);
    }

    /** 재활 기록 수정 폼 */
    @GetMapping("/{injuryId}/rehabilitations/{rehabilitationId}/edit")
    public String editRehabilitationForm(@PathVariable Long injuryId,
                                         @PathVariable Long rehabilitationId,
                                         @ModelAttribute("cond") InjurySearchCondition cond,
                                         BindingResult bindingResult,
                                         Model model) {
        model.addAttribute("form",
                RehabilitationForm.from(injuryService.getRehabilitation(injuryId, rehabilitationId)));
        return rehabilitationForm(model, injuryService.getInjuryDetail(injuryId).history().injury(), rehabilitationId);
    }

    /** 재활 기록 수정 처리 → 부상 상세 */
    @PostMapping("/{injuryId}/rehabilitations/{rehabilitationId}/edit")
    public String editRehabilitation(@PathVariable Long injuryId,
                                     @PathVariable Long rehabilitationId,
                                     @Valid @ModelAttribute("form") RehabilitationForm form,
                                     BindingResult bindingResult,
                                     @ModelAttribute("cond") InjurySearchCondition cond,
                                     BindingResult condBindingResult,
                                     Model model,
                                     RedirectAttributes ra) {
        if (!bindingResult.hasErrors()) {
            try {
                injuryService.updateRehabilitation(injuryId, rehabilitationId, form);
                ra.addFlashAttribute("message", "재활 기록이 수정되었습니다.");
                return redirectToDetail(injuryId, cond, ra);
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }
        return rehabilitationForm(model, injuryService.getInjuryDetail(injuryId).history().injury(), rehabilitationId);
    }

    /** 등록·수정 공용 폼 화면 (rehabilitationId 가 null 이면 등록) */
    private String rehabilitationForm(Model model, Injuries injury, Long rehabilitationId) {
        model.addAttribute("injury", injury);
        model.addAttribute("rehabilitationId", rehabilitationId);
        model.addAttribute("hospitals", injuryService.getHospitals());
        model.addAttribute("rehabStatuses", RehabilitationStatus.values());
        return "admin/injuries/rehab-form";
    }

    /** 상세 화면으로 리다이렉트 (목록 검색 조건 유지) */
    private static String redirectToDetail(Long injuryId, InjurySearchCondition cond, RedirectAttributes ra) {
        ra.addAttribute("injuryId", injuryId);
        if (StringUtils.hasText(cond.getKeyword())) ra.addAttribute("keyword", cond.getKeyword());
        if (cond.getStatus() != null) ra.addAttribute("status", cond.getStatus());
        if (cond.getAccidentType() != null) ra.addAttribute("accidentType", cond.getAccidentType());
        if (cond.getSportId() != null) ra.addAttribute("sportId", cond.getSportId());
        ra.addAttribute("page", cond.getPage());
        return "redirect:/admin/injuries/{injuryId}";
    }
}
