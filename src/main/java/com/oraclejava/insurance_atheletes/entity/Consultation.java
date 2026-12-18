package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Table(name = "consultations")
@Entity
@Data
public class Consultation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long consultationId;

    private Long athleteId;

    private Long policyId;

    private LocalDateTime consultationDate;

    private String consultationType;

    private String content;

    private Long satisfactionScore;

    private String consultationStatus;

    @ManyToOne
    private Athlete athlete;

    @ManyToOne
    private Policies policies;

}

