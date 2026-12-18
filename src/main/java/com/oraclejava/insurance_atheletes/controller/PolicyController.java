package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.dto.*;
import com.oraclejava.insurance_atheletes.entity.Policies;
import com.oraclejava.insurance_atheletes.entity.PolicyStatus;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.service.PolicyService;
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

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/policies")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    /**
     * 보험 계약 목록. 검색 조건: keyword(계약번호·선수명·상품명), status, expiring(만료 예정), page.
     * 잘못된 조건 값은 BindingResult로 받아 무시한다.
     */
    @GetMapping
    public String list(@ModelAttribute("cond") PolicySearchCondition cond,
                       BindingResult bindingResult,
                       HttpServletRequest request,
                       Model model) {
        Page<PolicyListRow> policies = policyService.searchPolicies(cond);
        PageNav nav = PageNav.of(policies, request);

        if (PageNav.isOutOfRange(policies, cond.getPage())) {
            return "redirect:" + nav.url(policies.getTotalPages());
        }

        model.addAttribute("policies", policies);
        model.addAttribute("nav", nav);
        model.addAttribute("summary", policyService.getStatusSummary());
        model.addAttribute("statuses", PolicyStatus.values());
        model.addAttribute("expiringDays", PolicyService.EXPIRING_DAYS);
        return "admin/policies/list";
    }

    /** 계약 상세. 목록 검색 조건(cond)은 복귀용. 갱신·해지 모달의 기본값도 여기서 채운다. */
    @GetMapping("/{policyId}")
    public String detail(@PathVariable Long policyId,
                         @ModelAttribute("cond") PolicySearchCondition cond,
                         BindingResult bindingResult,
                         Model model) {
        PolicyDetailView d = policyService.getPolicyDetail(policyId);
        Policies p = d.getPolicy();

        // 갱신 기본값: 기존 만료일 다음 날부터 364일 (기존 계약들과 같은 기간), 같은 월 보험료
        PolicyRenewForm renewForm = new PolicyRenewForm();
        LocalDate start = p.getEndDate() != null ? p.getEndDate().plusDays(1) : LocalDate.now();
        renewForm.setStartDate(start);
        renewForm.setEndDate(start.plusDays(364));
        renewForm.setMonthlyPremium(p.getMonthlyPremium());

        PolicyCancelForm cancelForm = new PolicyCancelForm();
        cancelForm.setCanceledDate(LocalDate.now());

        model.addAttribute("d", d);
        model.addAttribute("renewForm", renewForm);
        model.addAttribute("cancelForm", cancelForm);
        return "admin/policies/detail";
    }

    /** 계약 정보 수정 폼 */
    @GetMapping("/{policyId}/edit")
    public String editForm(@PathVariable Long policyId,
                           @ModelAttribute("cond") PolicySearchCondition cond,
                           BindingResult bindingResult,
                           Model model) {
        Policies policy = policyService.getPolicy(policyId);
        model.addAttribute("form", PolicyUpdateForm.from(policy));
        addEditFormAttributes(model, policy);
        return "admin/policies/edit";
    }

    /** 계약 정보 수정 처리 → 상세 화면 */
    @PostMapping("/{policyId}/edit")
    public String edit(@PathVariable Long policyId,
                       @Valid @ModelAttribute("form") PolicyUpdateForm form,
                       BindingResult bindingResult,
                       @ModelAttribute("cond") PolicySearchCondition cond,
                       BindingResult condBindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                policyService.updatePolicy(policyId, form);
                redirectAttributes.addFlashAttribute("message", "계약 정보가 수정되었습니다.");
                return redirectToDetail(policyId, cond, redirectAttributes);
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }
        addEditFormAttributes(model, policyService.getPolicy(policyId));
        return "admin/policies/edit";
    }

    /** 계약 갱신 → 성공 시 새 계약의 상세 화면, 실패 시 기존 계약 상세에 오류 표시 */
    @PostMapping("/{policyId}/renew")
    public String renew(@PathVariable Long policyId,
                        @Valid @ModelAttribute("renewForm") PolicyRenewForm form,
                        BindingResult bindingResult,
                        @ModelAttribute("cond") PolicySearchCondition cond,
                        BindingResult condBindingResult,
                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "갱신 실패: " + firstError(bindingResult));
            return redirectToDetail(policyId, cond, redirectAttributes);
        }
        try {
            Long newPolicyId = policyService.renewPolicy(policyId, form);
            Policies renewed = policyService.getPolicy(newPolicyId);
            redirectAttributes.addFlashAttribute("message",
                    "계약이 갱신되었습니다. 새 계약번호: " + renewed.getPolicyNumber());
            return redirectToDetail(newPolicyId, cond, redirectAttributes);
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "갱신 실패: " + e.getMessage());
            return redirectToDetail(policyId, cond, redirectAttributes);
        }
    }

    /** 계약 해지 → 상세 화면 */
    @PostMapping("/{policyId}/cancel")
    public String cancel(@PathVariable Long policyId,
                         @Valid @ModelAttribute("cancelForm") PolicyCancelForm form,
                         BindingResult bindingResult,
                         @ModelAttribute("cond") PolicySearchCondition cond,
                         BindingResult condBindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "해지 실패: " + firstError(bindingResult));
        } else {
            try {
                policyService.cancelPolicy(policyId, form);
                redirectAttributes.addFlashAttribute("message", "계약이 해지되었습니다.");
            } catch (IllegalStateException e) {
                redirectAttributes.addFlashAttribute("errorMessage", "해지 실패: " + e.getMessage());
            }
        }
        return redirectToDetail(policyId, cond, redirectAttributes);
    }

    private void addEditFormAttributes(Model model, Policies policy) {
        model.addAttribute("policy", policy);
        model.addAttribute("products", policyService.getProducts());
        model.addAttribute("editableStatuses", PolicyUpdateForm.EDITABLE_STATUSES);
        model.addAttribute("statusEditable", PolicyUpdateForm.EDITABLE_STATUSES.contains(policy.getPolicyStatus()));
    }

    /** 상세 화면으로 리다이렉트 (목록 검색 조건 유지) */
    private static String redirectToDetail(Long policyId, PolicySearchCondition cond, RedirectAttributes ra) {
        ra.addAttribute("policyId", policyId);
        if (StringUtils.hasText(cond.getKeyword())) ra.addAttribute("keyword", cond.getKeyword());
        if (cond.getStatus() != null) ra.addAttribute("status", cond.getStatus());
        if (cond.isExpiring()) ra.addAttribute("expiring", true);
        ra.addAttribute("page", cond.getPage());
        return "redirect:/admin/policies/{policyId}";
    }

    private static String firstError(BindingResult bindingResult) {
        return bindingResult.getAllErrors().isEmpty() ? "입력값을 확인해 주세요."
                : bindingResult.getAllErrors().get(0).getDefaultMessage();
    }
}
