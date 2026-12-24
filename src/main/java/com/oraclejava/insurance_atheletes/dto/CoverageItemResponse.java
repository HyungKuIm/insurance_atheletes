package com.oraclejava.insurance_atheletes.dto;

import java.math.BigDecimal;

public record CoverageItemResponse(
        Long coverageId,
        String coverageName,
        BigDecimal coverageAmount
) {
}
