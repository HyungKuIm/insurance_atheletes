package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.AthleteStatus;
import com.oraclejava.insurance_atheletes.entity.RiskLevel;

import java.math.BigDecimal;

/**
 * 프로선수 목록 한 행 (AthleteRepository.searchAthletes 의 native query 결과 projection).
 */
public interface AthleteListRow {

    Long getAthleteId();

    Long getUserId();

    String getAthleteName();

    String getSportName();

    String getTeamName();

    /** DB 값 그대로 (athletes.athelte_status) */
    String getStatus();

    /** 현재 유효(ACTIVE)한 보험 계약 ID. 없으면 미가입 */
    Long getActivePolicyId();

    /** 유효 계약의 최근 이탈 예측 위험도 (LOW / MEDIUM / HIGH / CRITICAL). 예측이 없으면 null */
    String getRiskLevel();

    /** 유효 계약의 최근 이탈 확률 (0~1) */
    BigDecimal getChurnProbability();

    default boolean isInsured() {
        return getActivePolicyId() != null;
    }

    default String getStatusLabel() {
        if (getStatus() == null) {
            return "-";
        }
        try {
            return AthleteStatus.valueOf(getStatus()).getLabel();
        } catch (IllegalArgumentException e) {
            return getStatus();
        }
    }

    default String getRiskLabel() {
        return RiskLevel.labelOf(getRiskLevel());
    }
}
