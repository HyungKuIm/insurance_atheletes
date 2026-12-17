package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.AthleteStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 회원 등록 폼. 회원·선수 항목과 검증 규칙은 {@link UserUpdateForm}을 그대로 쓰고,
 * 비밀번호와 '선수로 등록' 여부만 추가한다.
 */
@Getter
@Setter
public class UserCreateForm extends UserUpdateForm {

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    @Size(min = 8, max = 64, message = "비밀번호는 8~64자로 입력해 주세요.")
    private String password;

    @NotBlank(message = "비밀번호 확인을 입력해 주세요.")
    private String passwordConfirm;

    /** true면 선수 정보(종목·팀 등)도 함께 등록 */
    private boolean athlete;

    public static UserCreateForm empty() {
        UserCreateForm form = new UserCreateForm();
        form.setRole("ROLE_USER");
        form.setStatus("ACTIVE");
        form.setAthleteStatus(AthleteStatus.ACTIVE);
        form.athlete = true;
        return form;
    }
}
