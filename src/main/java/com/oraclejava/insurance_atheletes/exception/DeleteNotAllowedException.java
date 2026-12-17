package com.oraclejava.insurance_atheletes.exception;

/** 연관 데이터가 남아 있어 삭제할 수 없는 경우 */
public class DeleteNotAllowedException extends RuntimeException {

    public DeleteNotAllowedException(String message) {
        super(message);
    }
}
