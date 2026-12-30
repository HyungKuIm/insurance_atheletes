package com.oraclejava.insurance_atheletes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PaymentInfoResponse(

        // 보험 계약정보
        Long policyId,
        String policyNumber,
        String productName,
        String companyName,
        String athleteName,
        LocalDate startDate,
        LocalDate endDate,
        String policyStatus,

        // 보험료 납부정보
        Long paymentId,
        Integer installmentNo,
        BigDecimal premiumAmount,
        LocalDate dueDate,
        LocalDateTime paidAt,
        String paymentMethod,
        String paymentStatus
) {
}
