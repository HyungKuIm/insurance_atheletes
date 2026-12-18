package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.AthleteStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

/** 프로선수 목록 검색 조건 (모든 항목 선택 사항) */
@Getter
@Setter
public class AthleteSearchCondition {

    /** 종목 */
    private Long sportId;

    /** 선수 상태 */
    private AthleteStatus status;

    /** 선수명 또는 소속팀명 (부분 일치) */
    private String keyword;

    /** 1부터 시작 */
    private int page = 1;

    public String getKeywordOrNull() {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }

    public String getStatusNameOrNull() {
        return status != null ? status.name() : null;
    }
}
