package com.oraclejava.insurance_atheletes.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 제출 서류 확인 상태 (claim_documents.review_status) */
@Getter
@RequiredArgsConstructor
public enum DocumentReviewStatus {
    PENDING("확인 대기", "text-bg-warning"),
    VERIFIED("확인 완료", "text-bg-success"),
    REJECTED("보완 요청", "text-bg-danger");

    private final String label;
    private final String badge;
}
