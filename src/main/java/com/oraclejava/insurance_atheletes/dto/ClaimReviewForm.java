package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.ClaimStatus;
import com.oraclejava.insurance_atheletes.entity.Claims;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 청구 심사 결과 입력 폼 (상세 화면 하단).
 * 목록 검색 조건(ClaimSearchCondition)과 함께 바인딩되므로 필드명이 겹치지 않아야 한다 (status 사용 금지).
 */
@Getter
@Setter
public class ClaimReviewForm {

    /** 심사 결과로 고를 수 있는 상태. 지급완료(PAID)는 지급 처리의 결과이므로 여기서 고를 수 없다. */
    public static final List<ClaimStatus> REVIEW_RESULTS =
            List.of(ClaimStatus.REVIEWING, ClaimStatus.APPROVED, ClaimStatus.REJECTED);

    @NotNull(message = "심사 결과를 선택해 주세요.")
    private ClaimStatus reviewResult;

    /** 승인일 때만 사용 */
    @Digits(integer = 13, fraction = 0, message = "승인금액은 원 단위 숫자로 입력해 주세요.")
    private BigDecimal approvedAmount;

    /** 반려/보완일 때만 사용 */
    @Size(max = 255, message = "반려/보완 사유는 255자 이내로 입력해 주세요.")
    private String rejectionReason;

    /** 현재 심사 상태로 채운 폼. 아직 승인 전이면 승인금액은 승인 가능한 최대 금액을 제안한다. */
    public static ClaimReviewForm from(Claims claim) {
        ClaimReviewForm form = new ClaimReviewForm();
        form.reviewResult = REVIEW_RESULTS.contains(claim.getClaimStatus()) ? claim.getClaimStatus() : null;
        BigDecimal amount = claim.getClaimStatus() == ClaimStatus.APPROVED
                ? claim.getApprovedAmount() : claim.getMaxApprovableAmount();
        form.approvedAmount = amount == null ? null : amount.setScale(0, RoundingMode.DOWN);
        form.rejectionReason = claim.getRejectionReason();
        return form;
    }
}
