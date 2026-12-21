package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.ClaimDetailView;
import com.oraclejava.insurance_atheletes.dto.ClaimPaymentForm;
import com.oraclejava.insurance_atheletes.dto.ClaimReviewForm;
import com.oraclejava.insurance_atheletes.dto.ClaimSearchCondition;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.repository.ClaimPaymentRepository;
import com.oraclejava.insurance_atheletes.repository.RehabilitationRecordsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.oraclejava.insurance_atheletes.dto.ClaimStatusSummary;
import com.oraclejava.insurance_atheletes.entity.ClaimPayment;
import com.oraclejava.insurance_atheletes.entity.ClaimStatus;
import com.oraclejava.insurance_atheletes.entity.Claims;
import com.oraclejava.insurance_atheletes.entity.Sport;
import com.oraclejava.insurance_atheletes.repository.ClaimsRepository;
import com.oraclejava.insurance_atheletes.repository.SportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClaimServiceImpl implements ClaimService {

    private final ClaimsRepository claimsRepository;
    private final SportRepository sportRepository;
    private final RehabilitationRecordsRepository rehabilitationRecordsRepository;
    private final ClaimPaymentRepository claimPaymentRepository;
    private final ClaimDocumentService claimDocumentService;

    @Override
    public Page<Claims> searchClaims(ClaimSearchCondition condition) {
        // 정렬은 쿼리의 order by 로 고정
        PageRequest pageable = PageRequest.of(Math.max(condition.getPage(), 1) - 1, PAGE_SIZE);
        return claimsRepository.search(condition.getStatus(), condition.getSportId(),
                condition.getKeywordOrNull(), pageable);
    }

    @Override
    public ClaimStatusSummary getStatusSummary() {
        ClaimStatusSummary summary = new ClaimStatusSummary();
        for (Object[] row : claimsRepository.countGroupByStatus()) {
            summary.add((ClaimStatus) row[0], (Long) row[1]);
        }
        return summary;
    }

    @Override
    public ClaimDetailView getClaimDetail(Long claimId) {
        Claims claim = claimsRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "청구를 찾을 수 없습니다. id=" + claimId));
        return ClaimDetailView.builder()
                .claim(claim)
                .rehabilitations(rehabilitationRecordsRepository.findByInjuryId(claim.getInjuries().getInjuryId()))
                .payments(claimPaymentRepository.findByClaims_ClaimIdOrderByPaymentDateDescClaimPaymentIdDesc(claimId))
                .documents(claimDocumentService.getDocuments(claimId))
                .build();
    }

    @Override
    @Transactional
    public void reviewClaim(Long claimId, ClaimReviewForm form) {
        // 검증을 모두 마친 뒤에만 엔티티를 변경한다 (실패 시 같은 요청에서 상세 화면을 다시 그리므로)
        ClaimDetailView detail = getClaimDetailForUpdate(claimId);
        if (!detail.isReviewable()) {
            throw new IllegalStateException("이미 보험금이 지급된 청구는 심사 결과를 변경할 수 없습니다.");
        }
        Claims claim = detail.getClaim();
        ClaimStatus result = form.getReviewResult();
        if (result == null || !ClaimReviewForm.REVIEW_RESULTS.contains(result)) {
            throw new FieldValidationException("reviewResult", "선택할 수 없는 심사 결과입니다.");
        }
        switch (result) {
            case APPROVED -> claim.approve(validApprovedAmount(claim, form.getApprovedAmount()));
            case REJECTED -> {
                if (!StringUtils.hasText(form.getRejectionReason())) {
                    throw new FieldValidationException("rejectionReason", "반려/보완 사유를 입력해 주세요.");
                }
                claim.reject(form.getRejectionReason().trim());
            }
            default -> claim.startReview();
        }
    }

    @Override
    @Transactional
    public void payClaim(Long claimId, ClaimPaymentForm form) {
        ClaimDetailView detail = getClaimDetailForUpdate(claimId);
        if (!detail.isPayable()) {
            throw new IllegalStateException("승인 상태이고 아직 지급되지 않은 청구만 지급 처리할 수 있습니다.");
        }
        Claims claim = detail.getClaim();
        if (form.getPaymentDate().isBefore(claim.getClaimDate().toLocalDate())) {
            throw new IllegalStateException("지급일은 청구 접수일(" + claim.getClaimDate().toLocalDate() + ")보다 빠를 수 없습니다.");
        }
        claimPaymentRepository.save(ClaimPayment.paid(claim, claim.getApprovedAmount(),
                form.getPaymentDate().atStartOfDay()));
        claim.markPaid();
    }

    /** 청구 행을 먼저 잠근 뒤 최신 상태로 상세 조회 (이중 지급, 지급 중 심사 결과 변경 방지) */
    private ClaimDetailView getClaimDetailForUpdate(Long claimId) {
        claimsRepository.findByIdForUpdate(claimId);
        return getClaimDetail(claimId);
    }

    /** 승인금액: 0원 초과, 청구금액과 보장 한도 이내 */
    private static BigDecimal validApprovedAmount(Claims claim, BigDecimal amount) {
        if (amount == null) {
            throw new FieldValidationException("approvedAmount", "승인금액을 입력해 주세요.");
        }
        if (amount.signum() <= 0) {
            throw new FieldValidationException("approvedAmount", "승인금액은 0원보다 커야 합니다.");
        }
        BigDecimal max = claim.getMaxApprovableAmount();
        if (max != null && amount.compareTo(max) > 0) {
            throw new FieldValidationException("approvedAmount",
                    String.format("승인금액은 청구금액과 보장 한도 이내여야 합니다. (최대 %,d원)", max.longValue()));
        }
        return amount;
    }

    @Override
    public List<Sport> getSports() {
        return sportRepository.findAll(Sort.by("sportId"));
    }
}
