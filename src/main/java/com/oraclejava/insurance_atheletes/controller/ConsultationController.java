package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.dto.*;
import com.oraclejava.insurance_atheletes.entity.*;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.service.AthleteService;
import com.oraclejava.insurance_atheletes.service.ConsultationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/consultation")
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService consultationService;
    private final AthleteService athleteService;

    /**
     * 고객 상담 목록. 검색 조건: keyword(고객명 또는 계약번호), type, status, page.
     * 잘못된 조건 값은 BindingResult로 받아 무시한다.
     */
    @GetMapping
    public String list(@ModelAttribute("cond") ConsultationSearchCondition cond,
                       BindingResult bindingResult,
                       HttpServletRequest request,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        Page<Consultation> consultations = consultationService.searchConsultations(cond);
        PageNav nav = PageNav.of(consultations, request);

        if (PageNav.isOutOfRange(consultations, cond.getPage())) {
            // 삭제 직후 등: 받은 flash 메시지를 마지막 페이지로 한 번 더 넘긴다
            for (String key : new String[]{"message", "errorMessage"}) {
                if (model.containsAttribute(key)) {
                    redirectAttributes.addFlashAttribute(key, model.getAttribute(key));
                }
            }
            return "redirect:" + nav.url(consultations.getTotalPages());
        }

        model.addAttribute("consultations", consultations);
        model.addAttribute("nav", nav);
        model.addAttribute("summary", consultationService.getStatusSummary());
        model.addAttribute("types", ConsultationType.values());
        model.addAttribute("statuses", ConsultationStatus.values());
        return "admin/consultation/list";
    }

    /**
     * 상담 등록 화면.
     * <ul>
     *   <li>athleteId 없음(또는 존재하지 않음) → 1단계: 고객 검색·선택 (keyword = 선수명 또는 팀명)</li>
     *   <li>athleteId 있음 → 2단계: 상담 입력 폼 (유효 계약이 기본 선택)</li>
     * </ul>
     */
    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long athleteId,
                             @RequestParam(required = false) Long policyId,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(defaultValue = "1") int page,
                             HttpServletRequest request,
                             Model model) {
        Optional<Athlete> customer = consultationService.findCustomer(athleteId);
        if (customer.isEmpty()) {
            AthleteSearchCondition cond = new AthleteSearchCondition();
            cond.setKeyword(keyword);
            cond.setPage(page);
            Page<AthleteListRow> athletes = StringUtils.hasText(keyword)
                    ? athleteService.searchAthletes(cond) : Page.empty();
            model.addAttribute("athletes", athletes);
            model.addAttribute("nav", PageNav.of(athletes, request));
            model.addAttribute("keyword", keyword);
            return "admin/consultation/new";
        }

        // 기본 선택 계약: 요청한 policyId(그 고객의 계약일 때) → 유효 계약 → 최근 계약
        List<Policies> policies = consultationService.getCustomerPolicies(athleteId);
        Long defaultPolicyId = policies.stream().map(Policies::getPolicyId)
                .filter(id -> id.equals(policyId)).findFirst()
                .or(() -> policies.stream().filter(p -> p.getPolicyStatus() == PolicyStatus.ACTIVE)
                        .map(Policies::getPolicyId).findFirst())
                .orElse(policies.isEmpty() ? null : policies.get(0).getPolicyId());
        model.addAttribute("form", ConsultationCreateForm.empty(athleteId, defaultPolicyId));
        addCreateFormAttributes(model, customer.get(), policies);
        return "admin/consultation/new";
    }

    /** 상담 등록 처리 → 성공 시 등록된 상담의 상세 화면으로 이동 */
    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") ConsultationCreateForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Optional<Athlete> customer = consultationService.findCustomer(form.getAthleteId());
        if (customer.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "고객을 다시 선택해 주세요.");
            return "redirect:/admin/consultation/new";
        }

        if (!bindingResult.hasErrors()) {
            try {
                Long consultationId = consultationService.createConsultation(form);
                redirectAttributes.addAttribute("consultationId", consultationId);
                redirectAttributes.addFlashAttribute("message", "상담이 등록되었습니다.");
                return "redirect:/admin/consultation/{consultationId}";
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }
        addCreateFormAttributes(model, customer.get(), consultationService.getCustomerPolicies(form.getAthleteId()));
        return "admin/consultation/new";
    }

    private void addCreateFormAttributes(Model model, Athlete customer, List<Policies> policies) {
        model.addAttribute("customer", customer);
        model.addAttribute("policies", policies);
        model.addAttribute("types", ConsultationType.values());
        model.addAttribute("statuses", ConsultationStatus.values());
    }

    /** 상담 수정 폼 (목록 검색 조건 cond 는 저장·취소 후 복귀용) */
    @GetMapping("/{consultationId}/edit")
    public String editForm(@PathVariable Long consultationId,
                           @ModelAttribute("cond") ConsultationSearchCondition cond,
                           BindingResult bindingResult,
                           Model model) {
        Consultation consultation = consultationService.getConsultation(consultationId);
        model.addAttribute("form", ConsultationUpdateForm.from(consultation));
        addEditFormAttributes(model, consultation);
        return "admin/consultation/edit";
    }

    /** 상담 수정 처리 → 성공 시 상세 화면으로 이동 (목록 검색 조건 유지) */
    @PostMapping("/{consultationId}/edit")
    public String edit(@PathVariable Long consultationId,
                       @Valid @ModelAttribute("form") ConsultationUpdateForm form,
                       BindingResult bindingResult,
                       @ModelAttribute("cond") ConsultationSearchCondition cond,
                       BindingResult condBindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                consultationService.updateConsultation(consultationId, form);
                redirectAttributes.addFlashAttribute("message", "상담 정보가 수정되었습니다.");
                redirectAttributes.addAttribute("consultationId", consultationId);
                addListParams(redirectAttributes, cond);
                return "redirect:/admin/consultation/{consultationId}";
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }
        addEditFormAttributes(model, consultationService.getConsultation(consultationId));
        return "admin/consultation/edit";
    }

    private void addEditFormAttributes(Model model, Consultation consultation) {
        Athlete customer = consultation.getAthlete();
        model.addAttribute("consultation", consultation);
        model.addAttribute("customer", customer);
        model.addAttribute("policies", consultationService.getCustomerPolicies(customer.getAthleteId()));
        model.addAttribute("types", ConsultationType.values());
        model.addAttribute("statuses", ConsultationStatus.values());
    }

    /** 상담 삭제 → 목록으로 이동 (검색 조건 유지, 마지막 페이지를 넘으면 목록에서 마지막 페이지로 보정) */
    @PostMapping("/{consultationId}/delete")
    public String delete(@PathVariable Long consultationId,
                         @ModelAttribute("cond") ConsultationSearchCondition cond,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        consultationService.deleteConsultation(consultationId);
        redirectAttributes.addFlashAttribute("message", "상담(#" + consultationId + ")이 삭제되었습니다.");
        addListParams(redirectAttributes, cond);
        return "redirect:/admin/consultation";
    }

    /** 목록 검색 조건을 리다이렉트 쿼리 파라미터로 전달 (값이 있는 것만) */
    private static void addListParams(RedirectAttributes redirectAttributes, ConsultationSearchCondition cond) {
        if (StringUtils.hasText(cond.getKeyword())) redirectAttributes.addAttribute("keyword", cond.getKeyword());
        if (cond.getType() != null) redirectAttributes.addAttribute("type", cond.getType());
        if (cond.getStatus() != null) redirectAttributes.addAttribute("status", cond.getStatus());
        redirectAttributes.addAttribute("page", cond.getPage());
    }

    /** 상담 상세. 목록의 검색 조건(cond)은 '목록' 버튼 복귀용으로만 받는다. */
    @GetMapping("/{consultationId}")
    public String detail(@PathVariable Long consultationId,
                         @ModelAttribute("cond") ConsultationSearchCondition cond,
                         BindingResult bindingResult,
                         Model model) {
        model.addAttribute("d", consultationService.getConsultationDetail(consultationId));
        model.addAttribute("statuses", ConsultationStatus.values());
        return "admin/consultation/detail";
    }

    /**
     * 상담 상태 변경 → 상세 화면으로 이동 (목록 검색 조건 유지).
     * 새 상태는 'newStatus' 파라미터 ('status'는 목록 검색 조건과 이름이 겹치므로 사용하지 않음).
     */
    @PostMapping("/{consultationId}/status")
    public String changeStatus(@PathVariable Long consultationId,
                               @RequestParam(required = false) ConsultationStatus newStatus,
                               @ModelAttribute("cond") ConsultationSearchCondition cond,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        try {
            ConsultationStatus before = consultationService.changeStatus(consultationId, newStatus);
            redirectAttributes.addFlashAttribute("message", "상담 상태를 '"
                    + (before != null ? before.getLabel() : "-") + "' → '" + newStatus.getLabel() + "'(으)로 변경했습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        redirectAttributes.addAttribute("consultationId", consultationId);
        addListParams(redirectAttributes, cond);
        return "redirect:/admin/consultation/{consultationId}";
    }
}
