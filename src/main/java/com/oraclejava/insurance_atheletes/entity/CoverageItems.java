package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Table(name = "coverage_items")
@Entity
@Data
public class CoverageItems {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long coverageId;
    private Long productId;
    private String coverageName;
    private BigDecimal coverageLimit;
    private BigDecimal deductible;
    private String description;

    @ManyToOne
    private Products product;
    @OneToMany(mappedBy = "items")
    private List<Claims> claim = new ArrayList<>();
}
