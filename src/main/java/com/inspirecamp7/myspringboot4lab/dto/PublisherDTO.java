package com.inspirecamp7.myspringboot4lab.dto;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;

import jakarta.validation.constraints.*;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

public class PublisherDTO {

    // 1. 출판사 등록 및 수정 요청
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {

        @NotBlank(message = "Publisher name is required")
        @Size(max = 255)
        private String name;

        @PastOrPresent(
                message = "Established date cannot be in the future"
        )
        private LocalDate establishedDate;

        @Size(max = 255)
        private String address;
    }

    // 2. 출판사 소속 도서 요약 정보
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookSummary {

        private Long id;
        private String title;
        private String author;
        private String isbn;

        public static BookSummary fromEntity(Book book) {

            return BookSummary.builder()
                    .id(book.getId())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .isbn(book.getIsbn())
                    .build();
        }
    }

    // 3. 출판사 기본 정보 응답
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SimpleResponse {

        private Long id;
        private String name;
        private LocalDate establishedDate;
        private String address;
        private Long bookCount;

        public static SimpleResponse fromEntity(
                Publisher publisher, Long bookCount) {

            return SimpleResponse.builder()
                    .id(publisher.getId())
                    .name(publisher.getName())
                    .establishedDate(publisher.getEstablishedDate())
                    .address(publisher.getAddress())
                    .bookCount(bookCount)
                    .build();
        }
    }

    // 4. 출판사 상세 정보 응답
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {

        private Long id;
        private String name;
        private LocalDate establishedDate;
        private String address;
        private Long bookCount;

        private List<BookSummary> books;

        public static Response fromEntity(Publisher publisher) {

            List<BookSummary> books = publisher.getBooks()
                    .stream()
                    .map(BookSummary::fromEntity)
                    .toList();

            return Response.builder()
                    .id(publisher.getId())
                    .name(publisher.getName())
                    .establishedDate(publisher.getEstablishedDate())
                    .address(publisher.getAddress())
                    .bookCount((long) books.size())
                    .books(books)
                    .build();
        }
    }
}