package com.oraclejava.insurance_atheletes.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 보험금 청구 제출 서류 종류 (claim_documents.document_type) */
@Getter
@RequiredArgsConstructor
public enum DocumentType {
    CLAIM_FORM("보험금 청구서", true),
    DIAGNOSIS("진단서", true),
    MEDICAL_RECEIPT("진료비 영수증", true),
    MEDICAL_DETAIL("진료비 세부내역서", false),
    ACCIDENT_REPORT("사고 경위서", true),
    ID_COPY("신분증 사본", false),
    BANK_ACCOUNT("통장 사본", true),
    OTHER("기타", false);

    /** 화면 표시명 */
    private final String label;

    /** 청구 심사에 반드시 필요한 서류인지 (필수 서류 체크리스트) */
    private final boolean required;
}
