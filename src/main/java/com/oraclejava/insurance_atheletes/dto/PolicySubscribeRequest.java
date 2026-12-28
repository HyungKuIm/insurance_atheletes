package com.oraclejava.insurance_atheletes.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PolicySubscribeRequest(

        @NotNull(message = "보험상품을 선택해주세요.")
        Long productId,

        @NotNull(message = "보험 시작일을 입력해주세요.")
        @FutureOrPresent(message = "보험 시작일은 오늘 이후여야 합니다.")
        LocalDate startDate,

        @NotNull(message = "보험 만료일을 입력해주세요.")
        LocalDate endDate
) {
}
