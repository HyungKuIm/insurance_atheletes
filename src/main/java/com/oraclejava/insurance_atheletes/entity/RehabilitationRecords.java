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
    private Long injuryId;
    private LocalDateTime treatmentDate;
    private String treatmentType;
    private BigDecimal treatmentCost;
    private int recoveryProgress;
    private LocalDateTime expectedReturnDate;
    private LocalDateTime ActualReturnDate;
    private RehabilitationStatus rehabilitationStatus;
    private String notes;

    @ManyToOne
    private Injuries injuries;
    @ManyToOne
    private Hospitals hospital;
}
