package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table(name = "rehabilitation_records")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RehabilitationRecords {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rehabilitationId;

    /** 치료일 (DATE) */
    private LocalDate treatmentDate;

    private BigDecimal treatmentCost;
    private int recoveryProgress;

    private String treatmentType;
    private String notes;

    /** DB 컬럼이 DATE 타입이라 LocalDate */
    private LocalDate expectedReturnDate;
    private LocalDate actualReturnDate;

    @Enumerated(EnumType.STRING)
    private RehabilitationStatus rehabilitationStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "injury_id")
    private Injuries injuries;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private Hospitals hospital;

    /** 부상에 속한 새 재활 기록 (내용은 edit 으로 채움) */
    public static RehabilitationRecords forInjury(Injuries injury) {
        RehabilitationRecords record = new RehabilitationRecords();
        record.injuries = injury;
        return record;
    }

    /** 재활 기록 내용 수정 (대상 부상은 변경 불가) */
    public void edit(LocalDate treatmentDate, Hospitals hospital, String treatmentType, BigDecimal treatmentCost,
                     int recoveryProgress, LocalDate expectedReturnDate, LocalDate actualReturnDate,
                     RehabilitationStatus rehabilitationStatus, String notes) {
        this.treatmentDate = treatmentDate;
        this.hospital = hospital;
        this.treatmentType = treatmentType;
        this.treatmentCost = treatmentCost;
        this.recoveryProgress = recoveryProgress;
        this.expectedReturnDate = expectedReturnDate;
        this.actualReturnDate = actualReturnDate;
        this.rehabilitationStatus = rehabilitationStatus;
        this.notes = notes;
    }

    public void update(Long rehabilitationId, LocalDate treatmentDate, BigDecimal treatmentCost,
                                 int recoveryProgress, String treatmentType,
                                 String notes, LocalDate expectedReturnDate,
                                 LocalDate actualReturnDate,
                                 RehabilitationStatus rehabilitationStatus,
                                 Injuries injuries, Hospitals hospital) {
        this.rehabilitationId = rehabilitationId;
        this.treatmentDate = treatmentDate;
        this.treatmentCost = treatmentCost;
        this.recoveryProgress = recoveryProgress;
        this.treatmentType = treatmentType;
        this.notes = notes;
        this.expectedReturnDate = expectedReturnDate;
        this.actualReturnDate = actualReturnDate;
        this.rehabilitationStatus = rehabilitationStatus;
        this.injuries = injuries;
        this.hospital = hospital;
    }
}
