package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.BookDetail;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookDetailRepository
        extends JpaRepository<BookDetail, Long> {

    // 1. 도서 ID로 상세 정보 조회
    Optional<BookDetail> findByBookId(Long bookId);

    // 2. 상세 정보와 연결된 도서 함께 조회
    @Query("SELECT bd FROM BookDetail bd " +
            "JOIN FETCH bd.book " +
            "WHERE bd.id = :id")
    Optional<BookDetail> findByIdWithBook(
            @Param("id") Long id);

    // 3. 출판사로 상세 정보 조회
    List<BookDetail> findByPublisher(String publisher);
}