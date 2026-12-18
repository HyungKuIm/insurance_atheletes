package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.ConsultationStatus;
import com.oraclejava.insurance_atheletes.entity.ConsultationType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

/** 고객 상담 목록 검색 조건 (모든 항목 선택 사항) */
@Getter
@Setter
public class ConsultationSearchCondition {

    /** 고객명 또는 계약번호 (부분 일치) */
    private String keyword;

    /** 상담 유형 */
    private ConsultationType type;

    /** 상담 상태 */
    private ConsultationStatus status;

    /** 1부터 시작 */
    private int page = 1;

    public String getKeywordOrNull() {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }
}
