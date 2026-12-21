package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.RehabilitationRecords;
import com.oraclejava.insurance_atheletes.entity.RehabilitationStatus;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * 재활 기록 등록·수정 폼.
 * 목록 검색 조건(InjurySearchCondition)과 함께 바인딩되므로 필드명이 겹치지 않아야 한다 (status 사용 금지).
 */
@Getter
@Setter
public class RehabilitationForm {

    @NotNull(message = "치료일을 입력해 주세요.")
    @PastOrPresent(message = "치료일은 오늘 이후일 수 없습니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate treatmentDate;

    /** 병원 (선택 사항) */
    private Long hospitalId;

    @NotBlank(message = "치료 내용을 입력해 주세요.")
    @Size(max = 100, message = "치료 내용은 100자 이내로 입력해 주세요.")
    private String treatmentType;

    @PositiveOrZero(message = "치료비는 0원 이상이어야 합니다.")
    @Digits(integer = 13, fraction = 0, message = "치료비는 원 단위 숫자로 입력해 주세요.")
    private BigDecimal treatmentCost;

    @NotNull(message = "회복 진행률을 입력해 주세요.")
    @Min(value = 0, message = "회복 진행률은 0~100 사이여야 합니다.")
    @Max(value = 100, message = "회복 진행률은 0~100 사이여야 합니다.")
    private Integer recoveryProgress;

    @NotNull(message = "복귀 예정일을 입력해 주세요.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expectedReturnDate;

    @NotNull(message = "재활 상태를 선택해 주세요.")
    private RehabilitationStatus rehabilitationStatus;

    /** 실제 복귀일: 재활 완료일 때만 사용 (필수) */
    @PastOrPresent(message = "실제 복귀일은 오늘 이후일 수 없습니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate actualReturnDate;

    @Size(max = 1000, message = "메모는 1000자 이내로 입력해 주세요.")
    private String notes;

    /** 등록 기본값: 오늘 날짜, 나머지는 가장 최근 재활 기록에서 이어받음 */
    public static RehabilitationForm forNew(AthleteDetailView.InjuryHistory history) {
        RehabilitationForm form = new RehabilitationForm();
        form.treatmentDate = LocalDate.now();
        form.expectedReturnDate = history.getExpectedReturnDate();
        form.rehabilitationStatus = RehabilitationStatus.IN_PROGRESS;
        RehabilitationRecords latest = history.getLatest();
        if (latest != null) {
            form.hospitalId = latest.getHospital() == null ? null : latest.getHospital().getHospitalId();
            form.treatmentType = latest.getTreatmentType();
        }
        return form;
    }

    public static RehabilitationForm from(RehabilitationRecords r) {
        RehabilitationForm form = new RehabilitationForm();
        form.treatmentDate = r.getTreatmentDate();
        form.hospitalId = r.getHospital() == null ? null : r.getHospital().getHospitalId();
        form.treatmentType = r.getTreatmentType();
        form.treatmentCost = r.getTreatmentCost() == null ? null
                : r.getTreatmentCost().setScale(0, RoundingMode.DOWN);
        form.recoveryProgress = r.getRecoveryProgress();
        form.expectedReturnDate = r.getExpectedReturnDate();
        form.rehabilitationStatus = r.getRehabilitationStatus();
        form.actualReturnDate = r.getActualReturnDate();
        form.notes = r.getNotes();
        return form;
    }
}
