package com.inspirecamp7.myspringboot4lab.exception;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Data
public class ErrorObject {

    private Integer statusCode;

    private String message;

    private String timestamp;

    public String getTimestamp() {

        return LocalDateTime.now().format(
                DateTimeFormatter.ofPattern(
                        "yyyy-MM-dd HH:mm:ss E a",
                        Locale.KOREA
                )
        );
    }
}