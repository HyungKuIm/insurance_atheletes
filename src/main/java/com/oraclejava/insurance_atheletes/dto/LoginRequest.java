package com.oraclejava.insurance_atheletes.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/** 로그인 폼. 실패 시 이메일은 다시 채워 보여주고 비밀번호는 비운다. */
@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = "이메일을 입력해 주세요.")
    private String email;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    private String password;
}
