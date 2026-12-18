package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Table(name = "insurance_product")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Products {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    private String productName;
    private String productType;
    private BigDecimal basePremium;
    private int minAge;
    private int maxAge;
    private boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Companies companies;

    @OneToMany(mappedBy = "product")
    private List<Policies> policies = new ArrayList<>();

    @OneToMany(mappedBy = "product")
    private List<CoverageItems> items = new ArrayList<>();

    public void update(Long productId, String productName, String productType,
                    BigDecimal basePremium, int minAge, int maxAge,
                    boolean active, Companies companies, List<Policies> policies,
                    List<CoverageItems> items) {
        this.productId = productId;
        this.productName = productName;
        this.productType = productType;
        this.basePremium = basePremium;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.active = active;
        this.companies = companies;
        this.policies = policies;
        this.items = items;
    }
}
