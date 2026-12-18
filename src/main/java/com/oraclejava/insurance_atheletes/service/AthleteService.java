package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.AthleteDetailView;
import com.oraclejava.insurance_atheletes.dto.AthleteListRow;
import com.oraclejava.insurance_atheletes.dto.AthleteSearchCondition;
import com.oraclejava.insurance_atheletes.entity.Sport;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AthleteService {

    int PAGE_SIZE = 10;

    /** 프로선수 목록 검색 (페이지당 10건, 보험 가입 여부·이탈 위험 포함) */
    Page<AthleteListRow> searchAthletes(AthleteSearchCondition condition);

    /** 검색 조건의 종목 선택 목록 */
    List<Sport> getSports();

    /**
     * 선수 상세 통합 정보 (기본 정보, 요약 지표, 보험 계약, 부상·재활 이력, 이탈 위험). 없으면 404
     */
    AthleteDetailView getAthleteDetail(Long athleteId);
}
