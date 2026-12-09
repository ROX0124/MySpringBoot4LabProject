package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository
        extends JpaRepository<Book, Long> {

    // 1. ISBN으로 도서 조회
    Optional<Book> findByIsbn(String isbn);

    // 2. 저자로 도서 조회
    List<Book> findByAuthor(String author);

    // 3. ISBN 중복 검사
    boolean existsByIsbn(String isbn);

    // 4. 저자명 부분 검색
    List<Book> findByAuthorContaining(String author);

    // 5. 제목 부분 검색
    List<Book> findByTitleContaining(String title);

    // 6. ID로 도서 및 상세 정보 조회
    @Query("SELECT b FROM Book b " +
            "LEFT JOIN FETCH b.bookDetail " +
            "WHERE b.id = :id")
    Optional<Book> findByIdWithBookDetail(
            @Param("id") Long id);

    // 7. ISBN으로 도서 및 상세 정보 조회
    @Query("SELECT b FROM Book b " +
            "LEFT JOIN FETCH b.bookDetail " +
            "WHERE b.isbn = :isbn")
    Optional<Book> findByIsbnWithBookDetail(
            @Param("isbn") String isbn);

    // 8. 전체 도서 및 상세 정보 조회
    @Query("SELECT b FROM Book b " +
            "LEFT JOIN FETCH b.bookDetail")
    List<Book> findAllWithBookDetail();
}