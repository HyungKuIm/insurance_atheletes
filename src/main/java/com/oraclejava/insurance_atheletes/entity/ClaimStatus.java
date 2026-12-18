package com.oraclejava.insurance_atheletes.entity;

public enum ClaimStatus {
    SUBMITTED,  //청구 접수 중
    REVIEWING,  //청구 검토 중
    APPROVED,   //청구 승인
    REJECTED,   //청구 거절
    PAID        //보험금 지급 완료
}
