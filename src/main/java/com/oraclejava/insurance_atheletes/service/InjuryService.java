package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.AthleteDetailView.InjuryHistory;
import com.oraclejava.insurance_atheletes.dto.InjuryDetailView;
import com.oraclejava.insurance_atheletes.dto.InjurySearchCondition;
import com.oraclejava.insurance_atheletes.dto.InjuryStatusSummary;
import com.oraclejava.insurance_atheletes.dto.RehabilitationForm;
import com.oraclejava.insurance_atheletes.entity.Hospitals;
import com.oraclejava.insurance_atheletes.entity.InjuryStatus;
import com.oraclejava.insurance_atheletes.entity.RehabilitationRecords;
import com.oraclejava.insurance_atheletes.entity.Sport;
import org.springframework.data.domain.Page;

import java.util.List;

/** 부상 및 재활 관리 */
public interface InjuryService {

    int PAGE_SIZE = 10;

    /** 부상 목록 검색 (페이지당 10건, 최근 부상부터, 재활 기록 포함) */
    Page<InjuryHistory> searchInjuries(InjurySearchCondition condition);

    /** 전체·상태별 부상 건수 */
    InjuryStatusSummary getStatusSummary();

    /** 부상 상세 (선수·재활 기록·관련 보험금 청구). 없으면 404 */
    InjuryDetailView getInjuryDetail(Long injuryId);

    /**
     * 부상 상태 변경. 없으면 404.
     *
     * @throws IllegalArgumentException 상태 미선택 또는 현재와 같은 상태
     */
    void changeStatus(Long injuryId, InjuryStatus newStatus);

    /** 부상에 속한 재활 기록 1건. 없으면 404 */
    RehabilitationRecords getRehabilitation(Long injuryId, Long rehabilitationId);

    /**
     * 재활 기록 등록. 부상이 없으면 404.
     *
     * @throws com.oraclejava.insurance_atheletes.exception.FieldValidationException 날짜·진행률·병원이 올바르지 않음
     */
    void createRehabilitation(Long injuryId, RehabilitationForm form);

    /** 재활 기록 수정. 검증은 등록과 같고, 기록이 없으면 404 */
    void updateRehabilitation(Long injuryId, Long rehabilitationId, RehabilitationForm form);

    /** 병원 선택 목록 */
    List<Hospitals> getHospitals();

    /** 종목 선택 목록 */
    List<Sport> getSports();
}
