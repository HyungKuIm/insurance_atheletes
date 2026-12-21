package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.ClaimPaymentForm;
import com.oraclejava.insurance_atheletes.dto.ClaimReviewForm;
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

    /**
     * 심사 결과(심사중·승인·반려/보완) 저장. 청구가 없으면 404.
     *
     * @throws IllegalStateException 이미 보험금이 지급된 청구
     * @throws com.oraclejava.insurance_atheletes.exception.FieldValidationException 승인금액·사유가 올바르지 않음
     */
    void reviewClaim(Long claimId, ClaimReviewForm form);

    /**
     * 지급 처리: 승인금액 전액의 지급 내역을 저장하고 청구를 지급완료로 변경. 청구가 없으면 404.
     *
     * @throws IllegalStateException 승인 상태가 아니거나 이미 지급된 청구, 지급일이 접수일보다 빠름
     */
    void payClaim(Long claimId, ClaimPaymentForm form);

    /** 종목 선택 목록 */
    List<Sport> getSports();
}
