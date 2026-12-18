package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.PolicyStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

/** 보험 계약 목록 검색 조건 (모든 항목 선택 사항) */
@Getter
@Setter
public class PolicySearchCondition {

    /** 계약번호 / 선수명 / 상품명 (부분 일치) */
    private String keyword;

    /** 계약 상태 */
    private PolicyStatus status;

    /** true면 '만료 예정(30일)' 계약만 (상단 타일에서 선택) */
    private boolean expiring;

    /** 1부터 시작 */
    private int page = 1;

    public String getKeywordOrNull() {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }
}
