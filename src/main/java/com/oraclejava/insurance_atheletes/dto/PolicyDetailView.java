package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 보험 계약 상세 화면 데이터 (PolicyServiceImpl.getPolicyDetail 에서 조립) */
@Getter
@Builder
public class PolicyDetailView {

    /** 선수·회원·종목·팀·상품·보험사·이전 계약이 로딩된 계약 */
    private final Policies policy;

    /** 이 계약을 갱신해 만든 다음 계약 (없으면 null) */
    private final Policies nextPolicy;

    /** 상품 보장 항목 */
    private final List<CoverageItems> coverages;

    // ---- 보험료 납부 현황 ----
    private final List<Payments> payments;
    /** 총 납부금액 (paid_at 이 있는 건: 정상 + 연체 납부) */
    private final BigDecimal totalPaid;
    private final long paidCount;
    private final long lateCount;
    private final long unpaidCount;
    private final BigDecimal unpaidAmount;

    // ---- 이탈 가능성 분석 ----
    /** 대표 예측: 이 계약의 최근 예측, 없으면 이전 계약의 최근 예측 (없으면 null) */
    private final Prediction prediction;
    /** prediction 이 이전 계약의 것인지 */
    private final boolean predictionFromPrevious;
    /** 이 계약의 예측 이력 (최근부터) */
    private final List<Prediction> predictions;
    /** 현재 위험 신호 (실데이터 집계) */
    private final long claimCount;
    private final long rejectedClaimCount;
    private final long complaintCount;

    /** 상태 변경 이력 (오래된 것부터) */
    private final List<PSHistories> histories;

    // ---- 버튼 활성화 ----
    private final boolean renewable;
    private final String renewBlockedReason;
    private final boolean cancelable;

    /** 오늘 → 만료일까지 남은 일수 (지났으면 음수, 만료일 없으면 null) */
    public Long getDaysToEnd() {
        return policy.getEndDate() == null ? null : ChronoUnit.DAYS.between(LocalDate.now(), policy.getEndDate());
    }

    /** 정상 납부율 % (납기 도래 건 기준, 건이 없으면 null) */
    public Double getOnTimeRate() {
        long total = paidCount + lateCount + unpaidCount;
        return total == 0 ? null : Math.round(paidCount * 1000.0 / total) / 10.0;
    }

    /** 대표 예측의 위험 요인 코드 */
    public List<String> getRiskFactorCodes() {
        return prediction == null ? List.of() : AthleteDetailView.parseJsonStringArray(prediction.getRiskFactors());
    }

    /** 대표 예측 당시 지표 스냅샷 {"late_count": 2, ...} → 순서 유지 Map */
    public Map<String, Long> getFeatureSnapshot() {
        Map<String, Long> result = new LinkedHashMap<>();
        if (prediction == null || prediction.getFeatureSnapshot() == null) {
            return result;
        }
        Matcher m = Pattern.compile("\"(\\w+)\"\\s*:\\s*(-?\\d+)").matcher(prediction.getFeatureSnapshot());
        while (m.find()) {
            result.put(m.group(1), Long.parseLong(m.group(2)));
        }
        return result;
    }
}
