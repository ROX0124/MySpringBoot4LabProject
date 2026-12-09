package com.inspirecamp7.myspringboot4lab.dto;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

public class BookDTO {

    // 도서 등록 요청 DTO
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookCreateRequest {

        @NotBlank(message = "도서 제목은 필수입니다.")
        private String title;

        @NotBlank(message = "저자명은 필수입니다.")
        private String author;

        @NotBlank(message = "ISBN은 필수입니다.")
        @Pattern(
                regexp = "^[0-9]{13}$",
                message = "ISBN은 숫자 13자리여야 합니다."
        )
        private String isbn;

        @NotNull(message = "가격은 필수입니다.")
        @Min(value = 0, message = "가격은 0원 이상이어야 합니다.")
        private Integer price;

        @NotNull(message = "출판일은 필수입니다.")
        @PastOrPresent(message = "출판일은 미래일 수 없습니다.")
        private LocalDate publishDate;
    }

    // 도서 수정 요청 DTO
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookUpdateRequest {

        @Pattern(
                regexp = "(?s).*\\S.*",
                message = "도서 제목은 공백일 수 없습니다."
        )
        private String title;

        @Pattern(
                regexp = "(?s).*\\S.*",
                message = "저자명은 공백일 수 없습니다."
        )
        private String author;

        @Min(value = 0, message = "가격은 0원 이상이어야 합니다.")
        private Integer price;

        @PastOrPresent(message = "출판일은 미래일 수 없습니다.")
        private LocalDate publishDate;
    }

    // 도서 정보 응답 DTO
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookResponse {

        private Long id;
        private String title;
        private String author;
        private String isbn;
        private Integer price;
        private LocalDate publishDate;

        public static BookResponse fromEntity(Book book) {

            return BookResponse.builder()
                    .id(book.getId())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .isbn(book.getIsbn())
                    .price(book.getPrice())
                    .publishDate(book.getPublishDate())
                    .build();
        }
    }
    // 도서 등록 및 전체 수정 요청 DTO
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {

        @NotBlank(message = "도서 제목은 필수입니다.")
        private String title;

        @NotBlank(message = "저자명은 필수입니다.")
        private String author;

        @NotBlank(message = "ISBN은 필수입니다.")
        @Pattern(
                regexp = "^[0-9]{13}$",
                message = "ISBN은 숫자 13자리여야 합니다."
        )
        private String isbn;

        @NotNull(message = "가격은 필수입니다.")
        @Min(value = 0, message = "가격은 0원 이상이어야 합니다.")
        private Integer price;

        @NotNull(message = "출판일은 필수입니다.")
        @PastOrPresent(message = "출판일은 미래일 수 없습니다.")
        private LocalDate publishDate;

        @Valid
        private BookDetailDTO detailRequest;
    }
    // 도서 상세 정보 요청 DTO
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookDetailDTO {

        @Size(max = 255, message = "도서 설명은 255자 이하여야 합니다.")
        private String description;

        @Size(max = 255, message = "언어는 255자 이하여야 합니다.")
        private String language;

        @Min(value = 1, message = "페이지 수는 1 이상이어야 합니다.")
        private Integer pageCount;

        @Size(max = 255, message = "출판사명은 255자 이하여야 합니다.")
        private String publisher;

        @Size(max = 255, message = "표지 URL은 255자 이하여야 합니다.")
        private String coverImageUrl;

        @Size(max = 255, message = "판본은 255자 이하여야 합니다.")
        private String edition;
    }
    // 도서 상세 정보 응답 DTO
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookDetailResponse {

        private Long id;

        private String description;

        private String language;

        private Integer pageCount;

        private String publisher;

        private String coverImageUrl;

        private String edition;

        // Entity -> DTO 변환
        public static BookDetailResponse fromEntity(
                BookDetail detail) {

            if (detail == null) {
                return null;
            }

            return BookDetailResponse.builder()
                    .id(detail.getId())
                    .description(detail.getDescription())
                    .language(detail.getLanguage())
                    .pageCount(detail.getPageCount())
                    .publisher(detail.getPublisher())
                    .coverImageUrl(detail.getCoverImageUrl())
                    .edition(detail.getEdition())
                    .build();
        }
    }
    // 도서 응답 DTO
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {

        private Long id;

        private String title;

        private String author;

        private String isbn;

        private Integer price;

        private LocalDate publishDate;

        private BookDetailResponse detailResponse;

        // Entity -> DTO 변환
        public static Response fromEntity(Book book) {

            return Response.builder()
                    .id(book.getId())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .isbn(book.getIsbn())
                    .price(book.getPrice())
                    .publishDate(book.getPublishDate())
                    .detailResponse(
                            BookDetailResponse.fromEntity(
                                    book.getBookDetail()
                            )
                    )
                    .build();
        }
    }
}