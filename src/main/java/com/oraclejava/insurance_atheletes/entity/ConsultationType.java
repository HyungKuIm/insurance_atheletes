package com.oraclejava.insurance_atheletes.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConsultationType {
    INQUIRY("문의"),  // 문의
    COMPLAINT("불만");  // 불만

    /** 화면 표시명 */
    private final String label;
}
