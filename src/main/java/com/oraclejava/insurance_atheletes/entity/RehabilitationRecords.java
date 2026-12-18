package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table(name = "rehabilitation_records")
@Entity
@Data
public class RehabilitationRecords {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rehabilitationId;

    private BigDecimal treatmentCost;
    private int recoveryProgress;

    private String treatmentType;
    private String notes;

    private LocalDateTime expectedReturnDate;
    private LocalDateTime ActualReturnDate;

    @Enumerated(EnumType.STRING)
    private RehabilitationStatus rehabilitationStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "injury_id")
    private Injuries injuries;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private Hospitals hospital;

    public void update(Long rehabilitationId, BigDecimal treatmentCost,
                                 int recoveryProgress, String treatmentType,
                                 String notes, LocalDateTime expectedReturnDate,
                                 LocalDateTime actualReturnDate,
                                 RehabilitationStatus rehabilitationStatus,
                                 Injuries injuries, Hospitals hospital) {
        this.rehabilitationId = rehabilitationId;
        this.treatmentCost = treatmentCost;
        this.recoveryProgress = recoveryProgress;
        this.treatmentType = treatmentType;
        this.notes = notes;
        this.expectedReturnDate = expectedReturnDate;
        ActualReturnDate = actualReturnDate;
        this.rehabilitationStatus = rehabilitationStatus;
        this.injuries = injuries;
        this.hospital = hospital;
    }
}
