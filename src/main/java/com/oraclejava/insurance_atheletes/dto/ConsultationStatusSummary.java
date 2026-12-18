package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.ConsultationStatus;

import java.util.EnumMap;
import java.util.Map;

/** 상담 상태별 건수 (상단 요약 타일용, 검색 조건과 무관한 전체 기준) */
public class ConsultationStatusSummary {

    private final Map<ConsultationStatus, Long> counts = new EnumMap<>(ConsultationStatus.class);
    private long total;

    public void add(ConsultationStatus status, long count) {
        if (status != null) {
            counts.merge(status, count, Long::sum);
        }
        total += count;
    }

    public long getTotal() {
        return total;
    }

    public long getPending() {
        return count(ConsultationStatus.PENDING);
    }

    public long getInProgress() {
        return count(ConsultationStatus.IN_PROGRESS);
    }

    public long getCompleted() {
        return count(ConsultationStatus.COMPLETED);
    }

    public long count(ConsultationStatus status) {
        return counts.getOrDefault(status, 0L);
    }
}
