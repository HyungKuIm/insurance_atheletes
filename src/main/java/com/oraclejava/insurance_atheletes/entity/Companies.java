package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Table(name = "insurance_companies")
@Entity
@Data
public class Companies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long companyId;

    private String companyName;
    private String phone;
    private String website;

    @OneToMany(mappedBy = "companies")
    private List<Products> products = new ArrayList<>();
}
