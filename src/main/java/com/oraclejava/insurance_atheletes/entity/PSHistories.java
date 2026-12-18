package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Table(name = "policy_status_history")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PSHistories {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long historyId;

    private String changeReason;
    private LocalDateTime changeAt;

    @Enumerated(EnumType.STRING)
    private HistoryStatus previousStatus;

    @Enumerated(EnumType.STRING)
    private HistoryStatus newStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policies policies;

    public void update(Long historyId, String changeReason, LocalDateTime changeAt,
                       HistoryStatus previousStatus, HistoryStatus newStatus,
                       Policies policies) {
        this.historyId = historyId;
        this.changeReason = changeReason;
        this.changeAt = changeAt;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.policies = policies;
    }
}
