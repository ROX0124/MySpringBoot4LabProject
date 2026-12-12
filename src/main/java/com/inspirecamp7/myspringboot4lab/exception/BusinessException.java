package com.inspirecamp7.myspringboot4lab.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus httpStatus;

    private final ErrorCode errorCode;

    // 기존 생성자 1
    public BusinessException(String message) {

        super(message);

        this.httpStatus = HttpStatus.EXPECTATION_FAILED;
        this.errorCode = null;
    }

    // 기존 생성자 2
    public BusinessException(
            String message,
            HttpStatus httpStatus) {

        super(message);

        this.httpStatus = httpStatus;
        this.errorCode = null;
    }

    // 제출 2-5 신규 생성자
    public BusinessException(
            ErrorCode errorCode,
            Object... args) {

        super(errorCode.formatMessage(args));

        this.httpStatus = errorCode.getHttpStatus();
        this.errorCode = errorCode;
    }
}