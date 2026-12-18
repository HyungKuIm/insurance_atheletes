package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "injuries")
@Entity
@Data
public class Injuries {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long injuryId;
    private Long athleteId;
    private LocalDateTime injuryDate;
    @Enumerated(EnumType.STRING)
    private AccidentStatus accidentType;
    private String injuryType;
    private String body_part;
    private Severity severity;
    private String diagnosisCode;
    private String description;
    private int expectedRecoveryDays;
    @Enumerated(EnumType.STRING)
    private InjuryStatus injuryStatus;

    @ManyToOne
    private Athlete athlete;
    @OneToMany(mappedBy = "injuries")
    private List<Claims> claim = new ArrayList<>();
    @OneToMany(mappedBy = "injuries")
    private List<RehabilitationRecords> rehabilitation = new ArrayList<>();
}
