package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Table(name = "consultations")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Consultation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long consultationId;

    private LocalDateTime consultationDate;

    @Enumerated(EnumType.STRING)
    private ConsultationType consultationType;

    private String content;

    private Long satisfactionScore;

    @Enumerated(EnumType.STRING)
    private ConsultationStatus consultationStatus;

    /** FK 컬럼 athlete_id (JoinColumn을 지정하지 않으면 athlete_athlete_id를 찾음) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "athlete_id")
    private Athlete athlete;

    /** FK 컬럼 policy_id */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policies policies;

    /** 관리자 화면에서의 상담 등록 */
    public static Consultation create(Athlete athlete, Policies policy, LocalDateTime consultationDate,
                                      ConsultationType type, ConsultationStatus status,
                                      String content, Long satisfactionScore) {
        Consultation consultation = new Consultation();
        consultation.athlete = athlete;
        consultation.policies = policy;
        consultation.consultationDate = consultationDate;
        consultation.consultationType = type;
        consultation.consultationStatus = status;
        consultation.content = content;
        consultation.satisfactionScore = satisfactionScore;
        return consultation;
    }

    /** 관리자 화면에서의 상담 수정 (고객은 변경 불가) */
    public void update(Policies policy, LocalDateTime consultationDate, ConsultationType type,
                       ConsultationStatus status, String content, Long satisfactionScore) {
        this.policies = policy;
        this.consultationDate = consultationDate;
        this.consultationType = type;
        this.consultationStatus = status;
        this.content = content;
        this.satisfactionScore = satisfactionScore;
    }

    /** 상담 상태 변경 */
    public void changeStatus(ConsultationStatus status) {
        this.consultationStatus = status;
    }

}
