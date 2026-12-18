package com.oraclejava.insurance_atheletes.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AthleteStatus {
    ACTIVE("현역"),
    INJURED("부상"),
    REHABILITATING("재활"),
    RETIRED("은퇴"),
    FREE_AGENT("FA");

    /** 화면 표시명 */
    private final String label;
}
