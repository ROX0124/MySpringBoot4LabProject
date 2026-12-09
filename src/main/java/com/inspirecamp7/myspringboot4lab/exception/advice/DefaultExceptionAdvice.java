package com.inspirecamp7.myspringboot4lab.exception.advice;

import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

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

    // 2. DTO 유효성 검사 예외 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorObject>
    handleValidationException(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error ->
                        error.getField()
                                + ": "
                                + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ErrorObject errorObject = new ErrorObject();

        errorObject.setStatusCode(
                HttpStatus.BAD_REQUEST.value()
        );

        errorObject.setMessage(message);

        return new ResponseEntity<>(
                errorObject,
                HttpStatus.BAD_REQUEST
        );
    }
}