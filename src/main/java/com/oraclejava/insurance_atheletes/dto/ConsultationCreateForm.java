package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.ConsultationStatus;
import com.oraclejava.insurance_atheletes.entity.ConsultationType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 상담 등록 폼. 상담 항목과 검증 규칙은 {@link ConsultationUpdateForm}을 그대로 쓰고 고객만 추가한다.
 */
@Getter
@Setter
public class ConsultationCreateForm extends ConsultationUpdateForm {

    /** 고객(선수) — 1단계에서 선택 */
    @NotNull(message = "고객을 선택해 주세요.")
    private Long athleteId;

    /** 기본값: 지금(분 단위), 문의, 상담 대기 */
    public static ConsultationCreateForm empty(Long athleteId, Long defaultPolicyId) {
        ConsultationCreateForm form = new ConsultationCreateForm();
        form.athleteId = athleteId;
        form.setPolicyId(defaultPolicyId);
        form.setConsultationDate(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
        form.setConsultationType(ConsultationType.INQUIRY);
        form.setConsultationStatus(ConsultationStatus.PENDING);
        return form;
    }
}
