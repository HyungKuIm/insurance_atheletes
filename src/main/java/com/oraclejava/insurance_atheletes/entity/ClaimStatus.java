package com.oraclejava.insurance_atheletes.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ClaimStatus {
    SUBMITTED("접수 대기", "text-bg-warning"),   //청구 접수 중
    REVIEWING("심사중", "text-bg-primary"),      //청구 검토 중
    APPROVED("승인", "text-bg-info"),            //청구 승인
    REJECTED("반려/보완", "text-bg-danger"),      //청구 거절 (보완 요청 포함)
    PAID("지급완료", "text-bg-success");          //보험금 지급 완료

    /** 화면 표시명 */
    private final String label;

    /** 배지 CSS 클래스 */
    private final String badge;
}
