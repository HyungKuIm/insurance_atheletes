package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 선수 상세 통합 화면 데이터 (AthleteServiceImpl.getAthleteDetail 에서 조립).
 */
@Getter
@Builder
public class AthleteDetailView {

    /** 회원·팀·종목이 로딩된 선수 */
    private final Athlete athlete;

    // ---- 요약 지표 ----
    /** 가입 보험 건수 (전체 계약 이력) */
    private final int policyCount;
    /** 현재 유효(ACTIVE) 계약 건수 */
    private final int activePolicyCount;
    /** 누적 납입 보험료 */
    private final BigDecimal totalPaidPremium;
    /** 부상 이력 건수 */
    private final int injuryCount;
    /** 누적 보험금 지급액 */
    private final BigDecimal totalClaimPaid;

    // ---- 목록 ----
    /** 보험 계약 현황 (최근 계약부터) */
    private final List<Policies> policies;
    /** 부상 및 재활 이력 (최근 부상부터, 각 부상의 재활도 최근 치료부터) */
    private final List<InjuryHistory> injuries;
    /** 이탈 예측 이력 (최근 예측부터) */
    private final List<Prediction> predictions;

    // ---- 이탈 위험 ----
    /** 대표 이탈 예측: 유효 계약의 최근 예측, 없으면 전체 계약 중 최근 예측. 예측이 전혀 없으면 null */
    private final Prediction currentPrediction;
    /** currentPrediction 이 현재 유효 계약의 예측인지 */
    private final boolean currentFromActivePolicy;

    /** 대표 예측의 위험 요인 코드 목록 (risk_factors JSON 배열) */
    public List<String> getRiskFactorCodes() {
        return currentPrediction == null ? List.of() : parseJsonStringArray(currentPrediction.getRiskFactors());
    }

    /** ["A", "B"] 형태의 단순 JSON 문자열 배열 파싱 (risk_factors 전용) */
    static List<String> parseJsonStringArray(String json) {
        List<String> result = new ArrayList<>();
        if (json == null) {
            return result;
        }
        String body = json.trim();
        if (body.startsWith("[")) body = body.substring(1);
        if (body.endsWith("]")) body = body.substring(0, body.length() - 1);
        for (String token : body.split(",")) {
            String value = token.trim().replaceAll("^\"|\"$", "");
            if (!value.isEmpty()) {
                result.add(value);
            }
        }
        return result;
    }

    /** 부상 1건 + 그 재활 기록 (최근 치료부터) */
    public record InjuryHistory(Injuries injury, List<RehabilitationRecords> rehabilitations) {

        /** 가장 최근 재활 기록 (없으면 null) */
        public RehabilitationRecords getLatest() {
            return rehabilitations.isEmpty() ? null : rehabilitations.get(0);
        }

        /** 복귀 예정일: 최근 재활 기록 기준, 재활 기록이 없으면 부상일 + 예상 회복일수 */
        public LocalDate getExpectedReturnDate() {
            RehabilitationRecords latest = getLatest();
            return latest != null ? latest.getExpectedReturnDate()
                    : injury.getInjuryDate().toLocalDate().plusDays(injury.getExpectedRecoveryDays());
        }

        /** 복귀 예정일 대비 지연 일수 (미복귀면 오늘 기준, 회복된 부상은 복귀일이 있을 때만 계산). 지연이 없으면 0 */
        public long getReturnDelayDays() {
            RehabilitationRecords latest = getLatest();
            LocalDate returned = latest == null ? null : latest.getActualReturnDate();
            if (returned == null) {
                if (injury.getInjuryStatus() == InjuryStatus.RECOVERED) {
                    return 0;
                }
                returned = LocalDate.now();
            }
            return Math.max(0, ChronoUnit.DAYS.between(getExpectedReturnDate(), returned));
        }

        /** 재활 치료비 합계 */
        public BigDecimal getTotalTreatmentCost() {
            return rehabilitations.stream()
                    .map(RehabilitationRecords::getTreatmentCost)
                    .filter(java.util.Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }
}
