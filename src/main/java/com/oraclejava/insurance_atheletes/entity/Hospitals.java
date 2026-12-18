package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Table(name = "hospitals")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Hospitals {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long hospitalId;

    private String hospitalName;
    private String address;
    private String phone;
    private String specialty;

    @Enumerated(EnumType.STRING)
    private HospitalType hospitalType;

    @OneToMany(mappedBy = "hospital")
    private List<RehabilitationRecords> rehabilitationRecords = new ArrayList<>();

    public void update(Long hospitalId, String hospitalName, String address, String phone,
                     String specialty, HospitalType hospitalType,
                     List<RehabilitationRecords> rehabilitationRecords) {
        this.hospitalId = hospitalId;
        this.hospitalName = hospitalName;
        this.address = address;
        this.phone = phone;
        this.specialty = specialty;
        this.hospitalType = hospitalType;
        this.rehabilitationRecords = rehabilitationRecords;
    }
}
