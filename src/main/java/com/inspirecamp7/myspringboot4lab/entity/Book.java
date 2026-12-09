package com.inspirecamp7.myspringboot4lab.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "book")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String author;

    @Column(unique = true)
    private String isbn;

    private LocalDate publishDate;

    private Integer price;

    // 일대일 연관관계
    @OneToOne(
            mappedBy = "book",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY,
            orphanRemoval = true
    )
    @ToString.Exclude
    private BookDetail bookDetail;

    // 연관관계 편의 메서드
    public void setBookDetail(BookDetail bookDetail) {

        if (bookDetail != null
                && bookDetail.getBook() != null
                && bookDetail.getBook() != this) {

            throw new IllegalArgumentException(
                    "이미 다른 도서에 연결된 상세 정보입니다."
            );
        }

        if (this.bookDetail != null
                && this.bookDetail != bookDetail) {

            this.bookDetail.setBook(null);
        }

        this.bookDetail = bookDetail;

        if (bookDetail != null) {
            bookDetail.setBook(this);
        }
    }
}