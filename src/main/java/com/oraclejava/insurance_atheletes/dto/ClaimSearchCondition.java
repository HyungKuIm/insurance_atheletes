package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.ClaimStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

/** 보험금 청구 목록 검색 조건 (모든 항목 선택 사항) */
@Getter
@Setter
public class ClaimSearchCondition {

    /** 선수명 / 청구번호 / 부상명 (부분 일치) */
    private String keyword;

    /** 청구 상태 */
    private ClaimStatus status;

    /** 종목 */
    private Long sportId;

    /** 1부터 시작 */
    private int page = 1;

    public String getKeywordOrNull() {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }
}
