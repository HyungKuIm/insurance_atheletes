package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.Claims;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 부상/재활 상세 화면 데이터.
 *
 * @param history 부상(선수·회원·종목·팀 로딩) + 재활 기록 (최근 치료부터)
 * @param claims  이 부상으로 접수된 보험금 청구 (최근 접수부터)
 */
public record InjuryDetailView(AthleteDetailView.InjuryHistory history, List<Claims> claims) {

    /** 보험금 청구금액 합계 */
    public BigDecimal totalClaimAmount() {
        return claims.stream().map(Claims::getClaimAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
