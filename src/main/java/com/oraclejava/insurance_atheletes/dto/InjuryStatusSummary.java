package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.InjuryStatus;
import lombok.Getter;

import java.util.EnumMap;
import java.util.Map;

/** 부상 상태별 건수 (상단 타일용, 검색 조건과 무관한 전체 기준) */
public class InjuryStatusSummary {

    private final Map<InjuryStatus, Long> counts = new EnumMap<>(InjuryStatus.class);

    @Getter
    private long total;

    public void add(InjuryStatus status, long count) {
        if (status != null) {
            counts.merge(status, count, Long::sum);
        }
        total += count;
    }

    public long getInjured() { return counts.getOrDefault(InjuryStatus.INJURED, 0L); }

    public long getInTreatment() { return counts.getOrDefault(InjuryStatus.IN_TREATMENT, 0L); }

    public long getRecovered() { return counts.getOrDefault(InjuryStatus.RECOVERED, 0L); }
}
