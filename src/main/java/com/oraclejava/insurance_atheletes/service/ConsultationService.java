package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.ConsultationCreateForm;
import com.oraclejava.insurance_atheletes.dto.ConsultationDetailView;
import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.Policies;

import java.util.List;
import java.util.Optional;
import com.oraclejava.insurance_atheletes.dto.ConsultationSearchCondition;
import com.oraclejava.insurance_atheletes.dto.ConsultationStatusSummary;
import com.oraclejava.insurance_atheletes.dto.ConsultationUpdateForm;
import com.oraclejava.insurance_atheletes.entity.Consultation;
import com.oraclejava.insurance_atheletes.entity.ConsultationStatus;
import org.springframework.data.domain.Page;

public interface ConsultationService {

    int PAGE_SIZE = 10;

    /** 고객 상담 목록 검색 (페이지당 10건, 최근 상담부터, 고객·종목·계약 포함) */
    Page<Consultation> searchConsultations(ConsultationSearchCondition condition);

    /** 전체·상태별 상담 건수 */
    ConsultationStatusSummary getStatusSummary();

    /** 상담 상세 (고객·계약·이탈 예측·같은 고객의 상담 이력). 없으면 404 */
    ConsultationDetailView getConsultationDetail(Long consultationId);

    /**
     * 상담 상태 변경. 상담이 없으면 404.
     *
     * @return 변경 전 상태
     * @throws IllegalArgumentException 상태가 없거나 현재 상태와 같은 경우
     */
    ConsultationStatus changeStatus(Long consultationId, ConsultationStatus status);

    /** 상담 등록 대상 고객 (회원·종목·팀 포함). 없으면 empty */
    Optional<Athlete> findCustomer(Long athleteId);

    /** 고객의 보험 계약 목록 (상품 포함, 최근 계약부터) — 상담 대상 계약 선택용 */
    List<Policies> getCustomerPolicies(Long athleteId);

    /**
     * 상담 등록.
     *
     * @return 생성된 상담 ID
     * @throws com.oraclejava.insurance_atheletes.exception.FieldValidationException
     *         고객이 없거나, 계약이 해당 고객의 계약이 아닌 경우
     */
    Long createConsultation(ConsultationCreateForm form);

    /** 상담 단건 (고객·계약 등 포함) — 수정 화면용. 없으면 404 */
    Consultation getConsultation(Long consultationId);

    /**
     * 상담 수정 (고객은 변경 불가). 없으면 404.
     *
     * @throws com.oraclejava.insurance_atheletes.exception.FieldValidationException 계약이 해당 고객의 계약이 아닌 경우
     */
    void updateConsultation(Long consultationId, ConsultationUpdateForm form);

    /** 상담 삭제 (물리 삭제, consultations 를 참조하는 테이블 없음). 없으면 404 */
    void deleteConsultation(Long consultationId);
}
