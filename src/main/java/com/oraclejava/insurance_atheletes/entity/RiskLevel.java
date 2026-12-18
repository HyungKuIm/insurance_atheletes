package com.oraclejava.insurance_atheletes.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 이탈 위험도 (churn_predictions.risk_level) */
@Getter
@RequiredArgsConstructor
public enum RiskLevel {
    LOW("낮음", "fa-circle-check"),
    MEDIUM("보통", "fa-circle-exclamation"),
    HIGH("높음", "fa-triangle-exclamation"),
    CRITICAL("매우 높음", "fa-circle-xmark");

    private final String label;

    /** Font Awesome 아이콘 (색상만으로 위험도를 구분하지 않도록 라벨과 함께 표시) */
    private final String icon;

    public static String iconOf(String code) {
        for (RiskLevel level : values()) {
            if (level.name().equals(code)) {
                return level.icon;
            }
        }
        return "fa-circle-question";
    }

    /** 코드 → 표시명. 알 수 없는 코드는 그대로, null은 null */
    public static String labelOf(String code) {
        if (code == null) {
            return null;
        }
        for (RiskLevel level : values()) {
            if (level.name().equals(code)) {
                return level.label;
            }
        }
        return code;
    }
}
