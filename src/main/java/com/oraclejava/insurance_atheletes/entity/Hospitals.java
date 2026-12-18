package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Table(name = "hospitals")
@Entity
@Data
public class Hospitals {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long hospitalId;
    private String hospitalName;
    @Enumerated(EnumType.STRING)
    private HospitalType hospitalType;
    private String address;
    private String phone;
    private String specialty;

    @OneToMany(mappedBy = "hospital")
    private List<RehabilitationRecords> rehabilitationRecords = new ArrayList<>();
}
