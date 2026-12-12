package com.inspirecamp7.myspringboot4lab.dto;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.*;

import java.time.LocalDate;

public class BookDTO {

    // 1. 도서 등록 및 수정 요청
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {

        @NotBlank(message = "Book title is required")
        private String title;

        @NotBlank(message = "Author name is required")
        private String author;

        @NotBlank(message = "ISBN is required")
        @Pattern(
                regexp = "^(?:[0-9](?:-?[0-9]){9}|[0-9](?:-?[0-9]){12})$",
                message = "ISBN must be valid (10 or 13 digits, with or without hyphens)"
        )
        private String isbn;

        @NotNull(message = "Price is required")
        @Min(value = 0, message = "Price must be positive or zero")
        private Integer price;

        @NotNull(message = "Publish date is required")
        @PastOrPresent(
                message = "Publish date cannot be in the future"
        )
        private LocalDate publishDate;

        // 출판사 ID 추가
        @NotNull(message = "Publisher ID is required")
        private Long publisherId;

        @Valid
        private BookDetailDTO detailRequest;
    }

    // 2. 도서 상세 정보 요청
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookDetailDTO {

        @Size(max = 255)
        private String description;

        @Size(max = 255)
        private String language;

        @Min(value = 1, message = "Page count must be at least 1")
        private Integer pageCount;

        @Size(max = 255)
        private String publisher;

        @Size(max = 255)
        private String coverImageUrl;

        @Size(max = 255)
        private String edition;
    }

    // 3. 도서 상세 정보 응답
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

    // 4. 도서 기본 정보 및 연관 정보 응답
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

        // 출판사 정보
        private PublisherDTO.SimpleResponse publisher;

        // 도서 상세 정보
        private BookDetailResponse detail;

        public static Response fromEntity(Book book) {

            return fromEntity(book, null);
        }

        public static Response fromEntity(
                Book book, Long bookCount) {

            return Response.builder()
                    .id(book.getId())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .isbn(book.getIsbn())
                    .price(book.getPrice())
                    .publishDate(book.getPublishDate())
                    .publisher(
                            book.getPublisher() != null
                                    ? PublisherDTO.SimpleResponse.fromEntity(
                                    book.getPublisher(),
                                    bookCount
                            )
                                    : null
                    )
                    .detail(
                            BookDetailResponse.fromEntity(
                                    book.getBookDetail()
                            )
                    )
                    .build();
        }
    }
}