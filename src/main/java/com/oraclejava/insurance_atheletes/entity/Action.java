package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Table(name = "retention_actions")
@Entity
@Data
public class Action {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long actionId;

    private Long predictionId;

    private Long userId;

    private String actionType;

    private LocalDateTime actionDate;

    private String actionContent;

    private String actionResult;

    private LocalDate followUpDate;

    @ManyToOne
    private Prediction predictions;

    @ManyToOne
    private User user;

}

