package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "churn_predictions")
@Entity
@Data
public class Prediction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long predictionId;

    private Long policyId;

    private LocalDateTime predictedAt;

    private Long predictionHorizonDays;

    private BigDecimal churnProbability;

    private String riskLevel;

    private String modelVersion;

    private String featureSnapshot;

    private String riskFactors;

    private Boolean actualChurn;

    @ManyToOne
    private Policies policies;


    @OneToMany(mappedBy = "predictions")
    private List<Action> actions = new ArrayList<>();


}

