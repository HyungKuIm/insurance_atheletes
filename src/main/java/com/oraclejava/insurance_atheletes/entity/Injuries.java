package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "injuries")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Injuries {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long injuryId;
    private int expectedRecoveryDays;
    private LocalDateTime injuryDate;

    private String injuryType;
    private String body_part;
    private String diagnosisCode;
    private String description;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    private InjuryStatus injuryStatus;

    @Enumerated(EnumType.STRING)
    private AccidentStatus accidentType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "athletes_id")
    private Athlete athlete;

    @OneToMany(mappedBy = "injuries")
    private List<Claims> claim = new ArrayList<>();
    @OneToMany(mappedBy = "injuries")
    private List<RehabilitationRecords> rehabilitation = new ArrayList<>();

    /** 부상 상태 변경 */
    public void changeStatus(InjuryStatus newStatus) {
        this.injuryStatus = newStatus;
    }

    public void update(Long injuryId, int expectedRecoveryDays, LocalDateTime injuryDate,
                    String injuryType, String body_part, String diagnosisCode,
                    String description, Severity severity, InjuryStatus injuryStatus,
                    AccidentStatus accidentType, Athlete athlete, List<Claims> claim,
                    List<RehabilitationRecords> rehabilitation) {
        this.injuryId = injuryId;
        this.expectedRecoveryDays = expectedRecoveryDays;
        this.injuryDate = injuryDate;
        this.injuryType = injuryType;
        this.body_part = body_part;
        this.diagnosisCode = diagnosisCode;
        this.description = description;
        this.severity = severity;
        this.injuryStatus = injuryStatus;
        this.accidentType = accidentType;
        this.athlete = athlete;
        this.claim = claim;
        this.rehabilitation = rehabilitation;
    }
}
