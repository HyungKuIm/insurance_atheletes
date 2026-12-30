package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.*;
import com.oraclejava.insurance_atheletes.entity.Policies;
import com.oraclejava.insurance_atheletes.entity.Products;
import org.springframework.data.domain.Page;

import java.util.List;

public interface PolicyService {

    int PAGE_SIZE = 10;

    /** 만료 예정 기준 일수 */
    int EXPIRING_DAYS = 30;

    /**
     * 보험 계약 목록 검색 (페이지당 10건, 계약별 최근 이탈 예측 포함).
     * 기본 정렬은 최근 계약부터, '만료 예정' 조회 시에는 만료일이 가까운 순.
     */
    Page<PolicyListRow> searchPolicies(PolicySearchCondition condition);

    /** 전체·상태별·만료 예정 건수 */
    PolicyStatusSummary getStatusSummary();

    /** 계약 상세 (선수·계약·납부 현황·이탈 분석·상태 이력). 없으면 404 */
    PolicyDetailView getPolicyDetail(Long policyId);

    /** 계약 단건 (선수·상품 등 포함) — 수정 화면용. 없으면 404 */
    Policies getPolicy(Long policyId);

    /** 상품 선택 목록 (보험사 포함) */
    List<Products> getProducts();




    /**
     * 계약 정보 수정 (상품·월 보험료·기간, 그리고 허용된 범위의 상태). 상태가 바뀌면 이력 기록.
     *
     * @throws com.oraclejava.insurance_atheletes.exception.FieldValidationException 입력값 오류
     */
    void updatePolicy(Long policyId, PolicyUpdateForm form);

    /**
     * 신규 보험 가입
     * @return 새 계약 ID
     * @throws IllegalStateException 갱신할 수 없는 상태이거나 입력값 오류
     */
    Long subscribePolicy(
            Long athleteId,
            PolicySubscribeRequest request);

    /**
     * 계약 갱신: 새 계약(ACTIVE, 이전 계약 연결) 생성, 기존 계약은 RENEWED. 양쪽 모두 이력 기록.
     *
     * @return 새 계약 ID
     * @throws IllegalStateException 갱신할 수 없는 상태이거나 입력값 오류
     */
    Long renewPolicy(Long policyId, PolicyRenewForm form);

    /**
     * 계약 해지 (CANCELED, 해지일·사유 저장, 이력 기록).
     *
     * @throws IllegalStateException 해지할 수 없는 상태이거나 입력값 오류
     */
    void cancelPolicy(Long policyId, PolicyCancelForm form);

    PaymentInfoResponse getPaymentInfo(Long policyId, Long athleteId);
}
