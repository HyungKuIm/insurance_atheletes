package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.dto.ClaimDetailView;
import com.oraclejava.insurance_atheletes.dto.ClaimPaymentForm;
import com.oraclejava.insurance_atheletes.dto.ClaimReviewForm;
import com.oraclejava.insurance_atheletes.dto.ClaimSearchCondition;
import com.oraclejava.insurance_atheletes.dto.PageNav;
import com.oraclejava.insurance_atheletes.entity.ClaimStatus;
import com.oraclejava.insurance_atheletes.entity.Claims;
import com.oraclejava.insurance_atheletes.entity.DocumentReviewStatus;
import com.oraclejava.insurance_atheletes.entity.DocumentType;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.service.ClaimDocumentService;
import com.oraclejava.insurance_atheletes.service.ClaimService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Controller
@RequestMapping("/admin/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;
    private final ClaimDocumentService claimDocumentService;

    /**
     * 보험금 청구 목록. 검색 조건: status, sportId, keyword(선수명·청구번호·부상명), page.
     * 잘못된 조건 값은 BindingResult로 받아 무시한다.
     */
    @GetMapping
    public String list(@ModelAttribute("cond") ClaimSearchCondition cond,
                       BindingResult bindingResult,
                       HttpServletRequest request,
                       Model model) {
        Page<Claims> claims = claimService.searchClaims(cond);
        PageNav nav = PageNav.of(claims, request);

        if (PageNav.isOutOfRange(claims, cond.getPage())) {
            return "redirect:" + nav.url(claims.getTotalPages());
        }

        model.addAttribute("claims", claims);
        model.addAttribute("nav", nav);
        model.addAttribute("summary", claimService.getStatusSummary());
        model.addAttribute("statuses", ClaimStatus.values());
        model.addAttribute("sports", claimService.getSports());
        return "admin/claims/list";
    }

    /** 청구 상세. 목록 검색 조건(cond)은 복귀용. */
    @GetMapping("/{claimId}")
    public String detail(@PathVariable Long claimId,
                         @ModelAttribute("cond") ClaimSearchCondition cond,
                         BindingResult bindingResult,
                         Model model) {
        ClaimDetailView detail = claimService.getClaimDetail(claimId);
        model.addAttribute("reviewForm", ClaimReviewForm.from(detail.getClaim()));
        addDetailAttributes(model, detail);
        return "admin/claims/detail";
    }

    // ===================== 심사 결과 =====================

    /** 심사 결과 저장. 입력 오류면 입력값을 유지한 채 상세 화면을 다시 표시한다. */
    @PostMapping("/{claimId}/review")
    public String review(@PathVariable Long claimId,
                         @Valid @ModelAttribute("reviewForm") ClaimReviewForm form,
                         BindingResult bindingResult,
                         @ModelAttribute("cond") ClaimSearchCondition cond,
                         BindingResult condBindingResult,
                         Model model,
                         RedirectAttributes ra) {
        if (!bindingResult.hasErrors()) {
            try {
                claimService.reviewClaim(claimId, form);
                ra.addFlashAttribute("message",
                        "심사 결과를 '" + form.getReviewResult().getLabel() + "'(으)로 저장했습니다.");
                return redirectToDetail(claimId, cond, ra);
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            } catch (IllegalStateException e) {
                ra.addFlashAttribute("errorMessage", "심사 결과 저장 실패: " + e.getMessage());
                return redirectToDetail(claimId, cond, ra);
            }
        }
        addDetailAttributes(model, claimService.getClaimDetail(claimId));
        return "admin/claims/detail";
    }

    /** 승인된 청구의 보험금 지급 처리 → 상세 화면 */
    @PostMapping("/{claimId}/pay")
    public String pay(@PathVariable Long claimId,
                      @Valid @ModelAttribute("paymentForm") ClaimPaymentForm form,
                      BindingResult bindingResult,
                      @ModelAttribute("cond") ClaimSearchCondition cond,
                      BindingResult condBindingResult,
                      RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("errorMessage",
                    "지급 처리 실패: " + bindingResult.getAllErrors().get(0).getDefaultMessage());
        } else {
            try {
                claimService.payClaim(claimId, form);
                ra.addFlashAttribute("message", "보험금 지급 처리가 완료되었습니다.");
            } catch (IllegalStateException e) {
                ra.addFlashAttribute("errorMessage", "지급 처리 실패: " + e.getMessage());
            }
        }
        return redirectToDetail(claimId, cond, ra);
    }

    private static void addDetailAttributes(Model model, ClaimDetailView detail) {
        model.addAttribute("d", detail);
        model.addAttribute("paymentForm", new ClaimPaymentForm());
        model.addAttribute("reviewResults", ClaimReviewForm.REVIEW_RESULTS);
        model.addAttribute("documentTypes", DocumentType.values());
        model.addAttribute("reviewStatuses", DocumentReviewStatus.values());
        model.addAttribute("allowedExtensions", ClaimDocumentService.ALLOWED_EXTENSIONS);
    }

    // ===================== 제출 서류 =====================

    /** 서류 등록 (multipart) */
    @PostMapping("/{claimId}/documents")
    public String uploadDocument(@PathVariable Long claimId,
                                 @RequestParam(required = false) DocumentType documentType,
                                 @RequestParam(required = false) MultipartFile file,
                                 @ModelAttribute("cond") ClaimSearchCondition cond,
                                 BindingResult bindingResult,
                                 RedirectAttributes ra) {
        try {
            var doc = claimDocumentService.upload(claimId, documentType, file);
            ra.addFlashAttribute("message", "'" + doc.getDocumentType().getLabel() + "' 서류가 등록되었습니다.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", "서류 등록 실패: " + e.getMessage());
        }
        return redirectToDetail(claimId, cond, ra);
    }

    /** 서류 확인 결과 기록 (확인 완료 / 보완 요청 / 확인 대기로 되돌림) */
    @PostMapping("/{claimId}/documents/{documentId}/review")
    public String reviewDocument(@PathVariable Long claimId,
                                 @PathVariable Long documentId,
                                 @RequestParam(required = false) DocumentReviewStatus reviewStatus,
                                 @RequestParam(required = false) String reviewNote,
                                 @ModelAttribute("cond") ClaimSearchCondition cond,
                                 BindingResult bindingResult,
                                 RedirectAttributes ra) {
        try {
            claimDocumentService.review(claimId, documentId, reviewStatus, reviewNote);
            ra.addFlashAttribute("message", "서류 확인 결과를 '" + reviewStatus.getLabel() + "'(으)로 기록했습니다.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", "서류 확인 실패: " + e.getMessage());
        }
        return redirectToDetail(claimId, cond, ra);
    }

    /** 서류 삭제 */
    @PostMapping("/{claimId}/documents/{documentId}/delete")
    public String deleteDocument(@PathVariable Long claimId,
                                 @PathVariable Long documentId,
                                 @ModelAttribute("cond") ClaimSearchCondition cond,
                                 BindingResult bindingResult,
                                 RedirectAttributes ra) {
        claimDocumentService.delete(claimId, documentId);
        ra.addFlashAttribute("message", "서류가 삭제되었습니다.");
        return redirectToDetail(claimId, cond, ra);
    }

    /**
     * 서류 다운로드. Content-Type 은 업로드 시 브라우저가 보낸 값이 아니라 확장자로 정하고,
     * 항상 첨부(attachment)로 내려보낸다.
     */
    @GetMapping("/{claimId}/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long claimId, @PathVariable Long documentId) {
        ClaimDocumentService.DocumentFile f = claimDocumentService.load(claimId, documentId);
        String ext = StringUtils.getFilenameExtension(f.document().getStoredName());
        MediaType type = switch (ext == null ? "" : ext.toLowerCase(Locale.ROOT)) {
            case "pdf" -> MediaType.APPLICATION_PDF;
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
        return ResponseEntity.ok()
                .contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(f.document().getFileName(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(f.resource());
    }

    /** 상세 화면으로 리다이렉트 (목록 검색 조건 유지) */
    private static String redirectToDetail(Long claimId, ClaimSearchCondition cond, RedirectAttributes ra) {
        ra.addAttribute("claimId", claimId);
        if (StringUtils.hasText(cond.getKeyword())) ra.addAttribute("keyword", cond.getKeyword());
        if (cond.getStatus() != null) ra.addAttribute("status", cond.getStatus());
        if (cond.getSportId() != null) ra.addAttribute("sportId", cond.getSportId());
        ra.addAttribute("page", cond.getPage());
        return "redirect:/admin/claims/{claimId}";
    }
}
