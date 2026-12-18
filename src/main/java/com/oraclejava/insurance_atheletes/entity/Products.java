package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Table(name = "insurance_product")
@Entity
@Data
public class Products {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    private Long companyId;
    private String productName;
    private String productType;
    private String basePremium;
    private String minAge;
    private String maxAge;
    private boolean active;

    @ManyToOne
    private Companies companies;
    @OneToMany(mappedBy = "product")
    private List<Policies> policies = new ArrayList<>();
    @OneToMany(mappedBy = "product")
    private List<CoverageItems> items;
}
