package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Table(name = "insurance_companies")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Companies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long companyId;

    private String companyName;
    private String phone;
    private String website;

    @OneToMany(mappedBy = "companies")
    private List<Products> products = new ArrayList<>();

    public void update(Long companyId, String companyName, String phone,
                     String website, List<Products> products) {
        this.companyId = companyId;
        this.companyName = companyName;
        this.phone = phone;
        this.website = website;
        this.products = products;
    }
}
