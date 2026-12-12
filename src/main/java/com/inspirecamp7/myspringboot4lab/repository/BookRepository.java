package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository
        extends JpaRepository<Book, Long> {

    // ==========================================
    // 제출 2-4 기존 메서드
    // ==========================================

    // 1. ISBN으로 도서 조회
    Optional<Book> findByIsbn(String isbn);

    // 2. 저자명으로 도서 조회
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


    // ==========================================
    // 제출 2-5 신규 메서드
    // ==========================================

    // 9. 저자명 부분 검색 (대소문자 구분 없음)
    List<Book> findByAuthorContainingIgnoreCase(
            String author);

    // 10. 제목 부분 검색 (대소문자 구분 없음)
    List<Book> findByTitleContainingIgnoreCase(
            String title);

    // 11. 출판사별 도서 조회
    List<Book> findByPublisherId(Long publisherId);

    // 12. 출판사별 도서 수 조회
    Long countByPublisherId(Long publisherId);

    // 13. ID로 도서, 상세 정보, 출판사 조회
    @Query("SELECT b FROM Book b " +
            "LEFT JOIN FETCH b.bookDetail " +
            "LEFT JOIN FETCH b.publisher " +
            "WHERE b.id = :id")
    Optional<Book> findByIdWithAllDetails(
            @Param("id") Long id);

    // 14. 전체 도서, 상세 정보, 출판사 조회
    @Query("SELECT b FROM Book b " +
            "LEFT JOIN FETCH b.bookDetail " +
            "LEFT JOIN FETCH b.publisher")
    List<Book> findAllWithAllDetails();
    // 하이픈을 제거한 ISBN으로 도서 조회
    @Query(
            value = "SELECT * FROM book " +
                    "WHERE REPLACE(isbn, '-', '') = :isbn",
            nativeQuery = true
    )
    List<Book> findByNormalizedIsbn(
            @Param("isbn") String isbn);
}