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

    /** DB 컬럼명은 changed_at */
    @Column(name = "changed_at")
    private LocalDateTime changeAt;

    /** 계약 상태 이력이므로 계약과 같은 PolicyStatus 사용 (신규 계약은 null) */
    @Enumerated(EnumType.STRING)
    private PolicyStatus previousStatus;

    @Enumerated(EnumType.STRING)
    private PolicyStatus newStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policies policies;

    /** 상태 변경 이력 1건 생성 (변경 시각 = 지금) */
    public static PSHistories of(Policies policy, PolicyStatus previousStatus, PolicyStatus newStatus,
                                 String changeReason) {
        PSHistories history = new PSHistories();
        history.policies = policy;
        history.previousStatus = previousStatus;
        history.newStatus = newStatus;
        history.changeReason = changeReason;
        history.changeAt = LocalDateTime.now();
        return history;
    }

    public void update(Long historyId, String changeReason, LocalDateTime changeAt,
                       PolicyStatus previousStatus, PolicyStatus newStatus,
                       Policies policies) {
        this.historyId = historyId;
        this.changeReason = changeReason;
        this.changeAt = changeAt;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.policies = policies;
    }
}
