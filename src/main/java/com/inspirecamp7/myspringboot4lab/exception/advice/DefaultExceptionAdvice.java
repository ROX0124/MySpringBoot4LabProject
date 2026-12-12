package com.inspirecamp7.myspringboot4lab.exception.advice;

import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class DefaultExceptionAdvice {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    DefaultExceptionAdvice.class
            );

    // 1. 비즈니스 예외 처리
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorObject>
    handleResourceNotFoundException(
            BusinessException ex) {

        ErrorObject errorObject = new ErrorObject();

        errorObject.setStatusCode(
                ex.getHttpStatus().value()
        );

        errorObject.setMessage(ex.getMessage());

        LOGGER.error(ex.getMessage(), ex);

        return new ResponseEntity<>(
                errorObject,
                ex.getHttpStatus()
        );
    }

    // 2. DTO 유효성 검사 예외 처리 (제출 2-5)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>>
    handleValidationException(
            MethodArgumentNotValidException ex) {

        // 필드별 오류 메시지 저장
        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.putIfAbsent(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        // 오류 응답 데이터 생성
        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", 400);
        response.put("message", "Validation Failed");
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("errors", errors);

        // HTTP 400 Bad Request 반환
        return ResponseEntity.badRequest().body(response);
    }
}