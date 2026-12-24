package com.oraclejava.insurance_atheletes.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponse(
        Long productId,
        String productName,
        String productType,
        BigDecimal basePremium,
        boolean active,
        String companyName,
        List<CoverageItemResponse> items

) {
}
