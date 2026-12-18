package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Table(name = "coverage_items")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CoverageItems {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long coverageId;

    private String coverageName;
    private String description;

    private BigDecimal coverageLimit;
    private BigDecimal deductible;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Products product;

    @OneToMany(mappedBy = "items")
    private List<Claims> claim = new ArrayList<>();

    public void update(Long coverageId, String coverageName, String description,
                         BigDecimal coverageLimit, BigDecimal deductible,
                         Products product, List<Claims> claim) {
        this.coverageId = coverageId;
        this.coverageName = coverageName;
        this.description = description;
        this.coverageLimit = coverageLimit;
        this.deductible = deductible;
        this.product = product;
        this.claim = claim;
    }
}
