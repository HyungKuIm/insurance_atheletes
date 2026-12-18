package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "churn_predictions")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Prediction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long predictionId;

    private LocalDateTime predictedAt;

    private Long predictionHorizonDays;

    /** 이탈 확률 (0~1) */
    private BigDecimal churnProbability;

    /** LOW / MEDIUM / HIGH / CRITICAL ({@link RiskLevel}) */
    private String riskLevel;

    private String modelVersion;

    /** JSON 원문 (예: {"late_count": 0, ...}) */
    private String featureSnapshot;

    /** JSON 배열 원문 (예: ["PAYMENT_DELAY"]) */
    private String riskFactors;

    private Boolean actualChurn;

    /** FK 컬럼은 policy_id (JoinColumn을 지정하지 않으면 policies_policy_id를 찾음) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policies policies;


    @OneToMany(mappedBy = "predictions")
    private List<Action> actions = new ArrayList<>();

    /** 이탈 확률 % (0~100, 소수 1자리) — 프로그레스바용 */
    public double getProbabilityPercent() {
        return churnProbability == null ? 0
                : churnProbability.movePointRight(2).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    public String getRiskLabel() {
        return RiskLevel.labelOf(riskLevel);
    }

    public String getRiskIcon() {
        return RiskLevel.iconOf(riskLevel);
    }

    /** CSS 클래스 접미사 (risk-low 등) */
    public String getRiskCss() {
        return riskLevel == null ? "risk-unknown" : "risk-" + riskLevel.toLowerCase();
    }
}
