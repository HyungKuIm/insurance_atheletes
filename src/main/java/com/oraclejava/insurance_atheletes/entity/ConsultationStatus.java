package com.oraclejava.insurance_atheletes.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConsultationStatus {
    PENDING("상담 대기", "text-bg-warning"),        // 상담 대기
    IN_PROGRESS("상담 진행중", "text-bg-primary"),   // 상담 진행중
    FOLLOW_UP("추가 상담 필요", "text-bg-info"),     // 추가 상담 필요
    COMPLETED("상담 완료", "text-bg-success"),       // 상담 완료
    CANCELLED("상담 취소", "text-bg-secondary");     // 상담 취소

    /** 화면 표시명 */
    private final String label;

    /** 배지 CSS 클래스 */
    private final String badge;
}
