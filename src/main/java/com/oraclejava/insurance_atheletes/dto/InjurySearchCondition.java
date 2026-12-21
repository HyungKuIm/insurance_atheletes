package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.AccidentStatus;
import com.oraclejava.insurance_atheletes.entity.InjuryStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

/** 부상/재활 목록 검색 조건 (모든 항목 선택 사항) */
@Getter
@Setter
public class InjurySearchCondition {

    /** 선수명 / 부상명 / 부위 / 진단 코드 (부분 일치) */
    private String keyword;

    /** 부상 상태 */
    private InjuryStatus status;

    /** 사고 유형 */
    private AccidentStatus accidentType;

    /** 종목 */
    private Long sportId;

    /** 1부터 시작 */
    private int page = 1;

    public String getKeywordOrNull() {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }
}
