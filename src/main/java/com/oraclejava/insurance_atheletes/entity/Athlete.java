package com.oraclejava.insurance_atheletes.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "athletes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Athlete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long athleteId;

    private LocalDate birthDate;

    private String gender;

    private String position;

    private LocalDate debutDate;

    private BigDecimal annualSalary;

    /** DB 컬럼명이 'athelte_status'(오타)로 되어 있어 명시적으로 매핑 */
    @Enumerated(EnumType.STRING)
    @Column(name = "athelte_status")
    private AthleteStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sport_id")
    private Sport sport;

    @OneToMany(mappedBy = "athlete")
    private List<Policies> policies = new ArrayList<>();

    @OneToMany(mappedBy = "athlete")
    private List<Consultation> consultations = new ArrayList<>();

    @OneToMany(mappedBy = "athlete")
    private List<Injuries> injuries = new ArrayList<>();

    public static Athlete create(User user, Sport sport, Team team, String position, String gender,
                                 LocalDate birthDate, LocalDate debutDate,
                                 BigDecimal annualSalary, AthleteStatus status) {
        Athlete athlete = new Athlete();
        athlete.user = user;
        athlete.update(sport, team, position, gender, birthDate, debutDate, annualSalary, status);
        return athlete;
    }
  
    public void update(Sport sport, Team team, String position, String gender,
                       LocalDate birthDate, LocalDate debutDate,
                       BigDecimal annualSalary, AthleteStatus status) {
        this.sport = sport;
        this.team = team;
        this.position = position;
        this.gender = gender;
        this.birthDate = birthDate;
        this.debutDate = debutDate;
        this.annualSalary = annualSalary;
        this.status = status;
    }
}
