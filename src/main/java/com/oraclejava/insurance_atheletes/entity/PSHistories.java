package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Table(name = "policy_status_history")
@Entity
@Data
public class PSHistories {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long historyId;
    private Long policyId;
    @Enumerated(EnumType.STRING)
    private HistoryStatus previousStatus;
    @Enumerated(EnumType.STRING)
    private HistoryStatus newStatus;
    private String changeReason;
    private LocalDateTime changeAt;

    @ManyToOne
    private Policies policies;
}
