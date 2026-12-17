package com.oraclejava.insurance_atheletes.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Table(name="sports")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Sport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sportId;

    private String sportName;

    private String description;

    @OneToMany(mappedBy = "sport")
    private List<Team> teams = new ArrayList<>();

    @OneToMany(mappedBy = "sport")
    private List<Athlete> athletes = new ArrayList<>();

}
