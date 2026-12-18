package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.ClaimStatus;
import lombok.Getter;

import java.util.EnumMap;
import java.util.Map;

/** 보험금 청구 상태별 건수 (상단 타일용, 검색 조건과 무관한 전체 기준) */
public class ClaimStatusSummary {

    private final Map<ClaimStatus, Long> counts = new EnumMap<>(ClaimStatus.class);

    @Getter
    private long total;

    public void add(ClaimStatus status, long count) {
        if (status != null) {
            counts.merge(status, count, Long::sum);
        }
        total += count;
    }

    public long getSubmitted() { return count(ClaimStatus.SUBMITTED); }

    public long getReviewing() { return count(ClaimStatus.REVIEWING); }

    public long getApproved() { return count(ClaimStatus.APPROVED); }

    public long getPaid() { return count(ClaimStatus.PAID); }

    public long getRejected() { return count(ClaimStatus.REJECTED); }

    /** 상태별 건수 */
    public long count(ClaimStatus status) {
        return counts.getOrDefault(status, 0L);
    }

    public Map<ClaimStatus, Long> getCounts() {
        return counts;
    }
}
