package com.oraclejava.insurance_atheletes.entity;

public enum PolicyStatus {
    PENDING, //가입 심사 중
    ACTIVE, //정상 계약
    OVERDUE,    //보험료 연체
    LAPSED, //보험계약 실효
    CANCELLED,  //중도 해지
    EXPIRED,    //계약기간 만료
    RENEWED //갱신 완료
}
