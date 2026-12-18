package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.Consultation;
import com.oraclejava.insurance_atheletes.entity.ConsultationStatus;
import com.oraclejava.insurance_atheletes.entity.ConsultationType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 상담 수정 폼 (고객은 변경 불가). 등록 폼 {@link ConsultationCreateForm}이 이 클래스를 확장한다.
 */
@Getter
@Setter
public class ConsultationUpdateForm {

    /** 상담 대상 계약 (선택 사항, 고객의 계약이어야 함) */
    private Long policyId;

    /** &lt;input type="datetime-local"&gt; 형식 */
    @NotNull(message = "상담일시를 입력해 주세요.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime consultationDate;

    @NotNull(message = "상담 유형을 선택해 주세요.")
    private ConsultationType consultationType;

    @NotNull(message = "상담 상태를 선택해 주세요.")
    private ConsultationStatus consultationStatus;

    @NotBlank(message = "상담 내용을 입력해 주세요.")
    @Size(max = 2000, message = "상담 내용은 2000자 이내로 입력해 주세요.")
    private String content;

    /** 만족도 1~5 (선택 사항, '상담 완료'일 때만 저장) */
    @Min(value = 1, message = "만족도는 1~5 사이로 선택해 주세요.")
    @Max(value = 5, message = "만족도는 1~5 사이로 선택해 주세요.")
    private Long satisfactionScore;

    public static ConsultationUpdateForm from(Consultation c) {
        ConsultationUpdateForm form = new ConsultationUpdateForm();
        form.policyId = c.getPolicies() != null ? c.getPolicies().getPolicyId() : null;
        form.consultationDate = c.getConsultationDate() != null
                ? c.getConsultationDate().truncatedTo(ChronoUnit.MINUTES) : null;
        form.consultationType = c.getConsultationType();
        form.consultationStatus = c.getConsultationStatus();
        form.content = c.getContent();
        form.satisfactionScore = c.getSatisfactionScore();
        return form;
    }
}
