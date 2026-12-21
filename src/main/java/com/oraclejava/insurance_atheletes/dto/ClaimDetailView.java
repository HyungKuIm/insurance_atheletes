package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** 보험금 청구 상세 화면 데이터 (ClaimServiceImpl.getClaimDetail 에서 조립) */
@Getter
@Builder
public class ClaimDetailView {

    /** 계약·선수·회원·종목·팀·상품·보험사·부상·보장 항목이 로딩된 청구 */
    private final Claims claim;

    /** 해당 부상의 재활 기록 (최근 치료부터) */
    private final List<RehabilitationRecords> rehabilitations;

    /** 보험금 지급 내역 (최근부터) */
    private final List<ClaimPayment> payments;

    /** 제출 서류 (최근 제출부터) */
    private final List<ClaimDocument> documents;

    /** 실제 지급된 보험금 합계 */
    public BigDecimal getTotalPaid() {
        return payments.stream()
                .filter(p -> p.getPaymentStatus() == ClaimPaymentStatus.PAID)
                .map(ClaimPayment::getPaymentAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 재활 치료비 합계 */
    public BigDecimal getTotalTreatmentCost() {
        return rehabilitations.stream()
                .map(RehabilitationRecords::getTreatmentCost)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 가장 최근 재활 기록 (없으면 null) */
    public RehabilitationRecords getLatestRehabilitation() {
        return rehabilitations.isEmpty() ? null : rehabilitations.get(0);
    }

    /** 심사 결과를 입력할 수 있는지 (지급이 끝난 청구는 변경 불가) */
    public boolean isReviewable() {
        return claim.getClaimStatus() != ClaimStatus.PAID && payments.isEmpty();
    }

    /** 지급 처리할 수 있는지 (승인되었고 아직 지급 내역이 없는 청구) */
    public boolean isPayable() {
        return claim.getClaimStatus() == ClaimStatus.APPROVED && payments.isEmpty()
                && claim.getApprovedAmount() != null && claim.getApprovedAmount().signum() > 0;
    }

    /** 필수 서류 체크리스트 (종류별 가장 최근 제출본 기준) */
    public List<RequiredDocument> getChecklist() {
        return Arrays.stream(DocumentType.values())
                .filter(DocumentType::isRequired)
                .map(type -> new RequiredDocument(type, documents.stream()
                        .filter(d -> d.getDocumentType() == type)
                        .findFirst().orElse(null)))
                .toList();
    }

    /** 필수 서류 중 '확인 완료' 건수 */
    public long getVerifiedRequiredCount() {
        return getChecklist().stream().filter(RequiredDocument::isVerified).count();
    }

    /** 필수 서류 체크리스트 한 줄 */
    @Getter
    public static class RequiredDocument {
        private final DocumentType type;
        /** 가장 최근 제출본 (미제출이면 null) */
        private final ClaimDocument latest;

        RequiredDocument(DocumentType type, ClaimDocument latest) {
            this.type = type;
            this.latest = latest;
        }

        public boolean isSubmitted() {
            return latest != null;
        }

        public boolean isVerified() {
            return latest != null && latest.getReviewStatus() == DocumentReviewStatus.VERIFIED;
        }
    }
}
