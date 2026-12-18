package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.PolicyStatus;
import lombok.Getter;

import java.util.EnumMap;
import java.util.Map;

/** 보험 계약 요약 건수 (상단 타일용, 검색 조건과 무관한 전체 기준) */
public class PolicyStatusSummary {

    private final Map<PolicyStatus, Long> counts = new EnumMap<>(PolicyStatus.class);

    @Getter
    private long total;

    /** 만료 예정 (ACTIVE 이고 만료일이 오늘~N일 이내) */
    @Getter
    private long expiringSoon;

    public void add(PolicyStatus status, long count) {
        if (status != null) {
            counts.merge(status, count, Long::sum);
        }
        total += count;
    }

    public void setExpiringSoon(long expiringSoon) {
        this.expiringSoon = expiringSoon;
    }

    /** 정상 유지 */
    public long getActive() {
        return count(PolicyStatus.ACTIVE);
    }

    /** 가입 심사 중 */
    public long getPending() {
        return count(PolicyStatus.PENDING);
    }

    /** 계약 만료 */
    public long getExpired() {
        return count(PolicyStatus.EXPIRED);
    }

    /** 계약 해지 */
    public long getCanceled() {
        return count(PolicyStatus.CANCELED);
    }

    public long count(PolicyStatus status) {
        return counts.getOrDefault(status, 0L);
    }
}
