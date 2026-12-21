package com.oraclejava.insurance_atheletes.config;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 코드값 → 화면 표시명/배지 클래스. Thymeleaf에서 ${@codeLabels.policyStatus(p.policyStatus)} 처럼 사용.
 * 인자는 enum 또는 문자열 모두 가능하며, 모르는 코드는 원래 값을 그대로 보여준다.
 */
@Component("codeLabels")
public class CodeLabels {

    private static final Map<String, String> POLICY_STATUS = Map.of(
            "PENDING", "심사 중", "ACTIVE", "유효", "OVERDUE", "연체", "LAPSED", "실효",
            "CANCELED", "해지", "EXPIRED", "만료", "RENEWED", "갱신");

    private static final Map<String, String> POLICY_STATUS_BADGE = Map.of(
            "ACTIVE", "text-bg-success", "RENEWED", "text-bg-info", "EXPIRED", "text-bg-secondary",
            "OVERDUE", "text-bg-warning", "PENDING", "text-bg-light border",
            "CANCELED", "text-bg-danger", "LAPSED", "text-bg-danger");

    private static final Map<String, String> ACCIDENT_TYPE = Map.of(
            "MATCH", "경기 중", "TRAINING", "훈련 중");

    private static final Map<String, String> SEVERITY = Map.of(
            "MILD", "경증", "MODERATE", "중등도", "SEVERE", "중증", "CRITICAL", "위중");

    private static final Map<String, String> INJURY_STATUS = Map.of(
            "INJURED", "부상 중", "IN_TREATMENT", "치료 중", "RECOVERED", "회복");

    private static final Map<String, String> INJURY_STATUS_BADGE = Map.of(
            "INJURED", "text-bg-danger", "IN_TREATMENT", "text-bg-warning", "RECOVERED", "text-bg-success");

    private static final Map<String, String> REHAB_STATUS = Map.of(
            "IN_PROGRESS", "진행 중", "COMPLETED", "완료");

    private static final Map<String, String> RISK_FACTOR = Map.of(
            "PAYMENT_DELAY", "보험료 납부 지연", "SERVICE_REVIEW", "서비스 평가",
            "CLAIM_REJECTED", "보험금 청구 거절", "COMPLAINT", "민원");

    private static final Map<String, String> PAYMENT_STATUS = Map.of(
            "PAID", "정상 납부", "LATE", "연체 납부", "UNPAID", "미납");

    private static final Map<String, String> PAYMENT_STATUS_BADGE = Map.of(
            "PAID", "text-bg-success", "LATE", "text-bg-warning", "UNPAID", "text-bg-danger");

    private static final Map<String, String> PAYMENT_METHOD = Map.of(
            "CARD", "카드", "AUTO_DEBIT", "자동이체", "BANK_TRANSFER", "계좌이체",
            "VIRTUAL_ACCOUNT", "가상계좌", "EASY_PAY", "간편결제", "TEAM_PAYMENT", "구단 납부");

    /** 이탈 예측 지표 스냅샷 (churn_predictions.feature_snapshot) 키 */
    private static final Map<String, String> FEATURE = Map.of(
            "late_count", "보험료 연체", "claim_count", "보험금 청구",
            "rejected_count", "청구 거절", "complaint_count", "불만 상담");

    public String paymentStatus(Object code) {
        return label(PAYMENT_STATUS, code);
    }

    public String paymentStatusBadge(Object code) {
        return code == null ? "text-bg-light" : PAYMENT_STATUS_BADGE.getOrDefault(code.toString(), "text-bg-light border");
    }

    public String paymentMethod(Object code) {
        return label(PAYMENT_METHOD, code);
    }

    public String feature(Object code) {
        return label(FEATURE, code);
    }

    public String policyStatus(Object code) {
        return label(POLICY_STATUS, code);
    }

    public String policyStatusBadge(Object code) {
        return code == null ? "text-bg-light" : POLICY_STATUS_BADGE.getOrDefault(code.toString(), "text-bg-light border");
    }

    public String accidentType(Object code) {
        return label(ACCIDENT_TYPE, code);
    }

    public String severity(Object code) {
        return label(SEVERITY, code);
    }

    public String injuryStatus(Object code) {
        return label(INJURY_STATUS, code);
    }

    public String injuryStatusBadge(Object code) {
        return code == null ? "text-bg-light" : INJURY_STATUS_BADGE.getOrDefault(code.toString(), "text-bg-light border");
    }

    public String rehabStatus(Object code) {
        return label(REHAB_STATUS, code);
    }

    public String riskFactor(Object code) {
        return label(RISK_FACTOR, code);
    }

    private static String label(Map<String, String> labels, Object code) {
        if (code == null) {
            return "-";
        }
        String key = code.toString();
        return labels.getOrDefault(key, key);
    }
}
