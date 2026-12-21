package com.oraclejava.insurance_atheletes.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** 보험금 지급 처리 폼 (청구 상세 화면 하단). 지급액은 입력받지 않고 승인금액 전액으로 한다. */
@Getter
@Setter
public class ClaimPaymentForm {

    @NotNull(message = "지급일을 입력해 주세요.")
    @PastOrPresent(message = "지급일은 오늘 이후일 수 없습니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate paymentDate = LocalDate.now();
}
