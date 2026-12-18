package com.oraclejava.insurance_atheletes.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 계약 갱신 폼 (상세 화면 모달) */
@Getter
@Setter
public class PolicyRenewForm {

    @NotNull(message = "갱신 계약 시작일을 입력해 주세요.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "갱신 계약 만료일을 입력해 주세요.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @NotNull(message = "월 보험료를 입력해 주세요.")
    @PositiveOrZero(message = "월 보험료는 0 이상이어야 합니다.")
    @Digits(integer = 13, fraction = 2, message = "월 보험료 형식이 올바르지 않습니다.")
    private BigDecimal monthlyPremium;
}
