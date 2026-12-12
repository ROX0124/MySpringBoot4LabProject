package com.inspirecamp7.myspringboot4lab.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Book 관련 오류
    BOOK_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Book not found with id: %s"
    ),

    BOOK_ISBN_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Book not found with ISBN: %s"
    ),

    ISBN_DUPLICATE(
            HttpStatus.CONFLICT,
            "Book already exists with ISBN: %s"
    ),

    // Publisher 관련 오류
    PUBLISHER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Publisher not found with id: %s"
    ),

    PUBLISHER_NAME_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Publisher not found with name: %s"
    ),

    PUBLISHER_DUPLICATE(
            HttpStatus.CONFLICT,
            "Publisher already exists with name: %s"
    ),

    PUBLISHER_HAS_BOOKS(
            HttpStatus.CONFLICT,
            "Cannot delete publisher with id: %s. It has %s books"
    ),

    // 공통 오류
    INVALID_INPUT(
            HttpStatus.BAD_REQUEST,
            "Validation Failed"
    ),

    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Internal Server Error"
    );

    private final HttpStatus httpStatus;

    private final String message;

    public String formatMessage(Object... args) {

        return String.format(message, args);
    }
}