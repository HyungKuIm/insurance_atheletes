package com.oraclejava.insurance_atheletes.exception;

import lombok.Getter;

/**
 * DB 조회가 필요한 입력값 검증(이메일 중복, 팀-종목 불일치 등) 실패.
 * 컨트롤러에서 BindingResult.rejectValue(field, ...)로 변환해 폼에 표시한다.
 */
@Getter
public class FieldValidationException extends RuntimeException {

    private final String field;

    public FieldValidationException(String field, String message) {
        super(message);
        this.field = field;
    }
}
