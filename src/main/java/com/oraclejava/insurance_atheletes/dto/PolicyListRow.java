package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.Policies;
import com.oraclejava.insurance_atheletes.entity.PolicyStatus;
import com.oraclejava.insurance_atheletes.entity.Prediction;
import lombok.Getter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** 보험 계약 목록 한 행: 계약(선수·종목·상품 로딩됨) + 그 계약의 최근 이탈 예측 */
@Getter
public class PolicyListRow {

    private final Policies policy;

    /** 최근 이탈 예측 (없으면 null) */
    private final Prediction prediction;

    /** 오늘 → 만료일까지 남은 일수 (만료일 없으면 null, 지났으면 음수) */
    private final Long daysToEnd;

    public PolicyListRow(Policies policy, Prediction prediction, LocalDate today) {
        this.policy = policy;
        this.prediction = prediction;
        this.daysToEnd = policy.getEndDate() == null ? null : ChronoUnit.DAYS.between(today, policy.getEndDate());
    }

    /** 유효 계약이면서 만료일이 30일 이내로 남음 */
    public boolean isExpiringSoon() {
        return policy.getPolicyStatus() == PolicyStatus.ACTIVE && daysToEnd != null && daysToEnd >= 0 && daysToEnd <= 30;
    }

    /** 유효 계약인데 만료일이 이미 지남 (데이터 확인 필요) */
    public boolean isOverdueEnd() {
        return policy.getPolicyStatus() == PolicyStatus.ACTIVE && daysToEnd != null && daysToEnd < 0;
    }
}
