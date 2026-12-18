package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.Consultation;
import com.oraclejava.insurance_atheletes.entity.Prediction;

import java.util.List;

/**
 * 고객 상담 상세 화면 데이터.
 *
 * @param consultation     고객·종목·팀·계약·상품이 로딩된 상담
 * @param history          같은 고객의 전체 상담 이력 (최근부터, 현재 상담 포함)
 * @param policyPrediction 상담 대상 계약의 최근 이탈 예측 (없으면 null)
 */
public record ConsultationDetailView(Consultation consultation,
                                     List<Consultation> history,
                                     Prediction policyPrediction) {

    /** 같은 고객의 불만 상담 건수 */
    public long getComplaintCount() {
        return history.stream()
                .filter(c -> c.getConsultationType() != null && "COMPLAINT".equals(c.getConsultationType().name()))
                .count();
    }

    /** 같은 고객의 평균 만족도 (소수 1자리, 점수가 없으면 null) */
    public Double getAverageSatisfaction() {
        return history.stream()
                .filter(c -> c.getSatisfactionScore() != null)
                .mapToLong(Consultation::getSatisfactionScore)
                .average()
                .stream().map(v -> Math.round(v * 10) / 10.0).boxed().findFirst().orElse(null);
    }
}
