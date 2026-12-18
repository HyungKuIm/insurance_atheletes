package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.Policies;
import com.oraclejava.insurance_atheletes.entity.PolicyStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

/** 계약 정보 수정 폼 */
@Getter
@Setter
public class PolicyUpdateForm {

    /**
     * 수정 화면에서 직접 고를 수 있는 상태.
     * 갱신(RENEWED)·해지(CANCELED)는 전용 버튼으로만 처리하고, 그 상태의 계약은 상태를 바꿀 수 없다.
     */
    public static final Set<PolicyStatus> EDITABLE_STATUSES = EnumSet.of(
            PolicyStatus.PENDING, PolicyStatus.ACTIVE, PolicyStatus.OVERDUE, PolicyStatus.LAPSED, PolicyStatus.EXPIRED);

    @NotNull(message = "보험 상품을 선택해 주세요.")
    private Long productId;

    @NotNull(message = "월 보험료를 입력해 주세요.")
    @PositiveOrZero(message = "월 보험료는 0 이상이어야 합니다.")
    @Digits(integer = 13, fraction = 2, message = "월 보험료 형식이 올바르지 않습니다.")
    private BigDecimal monthlyPremium;

    @NotNull(message = "계약 시작일을 입력해 주세요.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "계약 만료일을 입력해 주세요.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    /** 변경할 상태 (현재 상태가 갱신·해지면 무시) */
    private PolicyStatus policyStatus;

    public static PolicyUpdateForm from(Policies p) {
        PolicyUpdateForm form = new PolicyUpdateForm();
        form.productId = p.getProduct().getProductId();
        form.monthlyPremium = p.getMonthlyPremium() == null ? null
                : new BigDecimal(p.getMonthlyPremium().stripTrailingZeros().toPlainString());
        form.startDate = p.getStartDate();
        form.endDate = p.getEndDate();
        form.policyStatus = p.getPolicyStatus();
        return form;
    }
}
