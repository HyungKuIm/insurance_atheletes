package com.oraclejava.insurance_atheletes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** 계약 해지 폼 (상세 화면 모달) */
@Getter
@Setter
public class PolicyCancelForm {

    @NotNull(message = "해지일을 입력해 주세요.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate canceledDate;

    @NotBlank(message = "해지 사유를 입력해 주세요.")
    @Size(max = 255, message = "해지 사유는 255자 이내로 입력해 주세요.")
    private String cancelReason;
}
