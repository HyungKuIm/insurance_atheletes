package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.ClaimSearchCondition;
import com.oraclejava.insurance_atheletes.dto.ClaimStatusSummary;
import com.oraclejava.insurance_atheletes.entity.Claims;
import com.oraclejava.insurance_atheletes.entity.Sport;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ClaimService {

    int PAGE_SIZE = 10;

    /** 보험금 청구 목록 검색 (페이지당 10건, 최근 접수부터, 선수·종목·부상 포함) */
    Page<Claims> searchClaims(ClaimSearchCondition condition);

    /** 전체·상태별 청구 건수 */
    ClaimStatusSummary getStatusSummary();

    /** 청구 상세 (선수·계약·부상·재활·제출 서류·보험금 지급). 없으면 404 */
    com.oraclejava.insurance_atheletes.dto.ClaimDetailView getClaimDetail(Long claimId);

    /** 종목 선택 목록 */
    List<Sport> getSports();
}
