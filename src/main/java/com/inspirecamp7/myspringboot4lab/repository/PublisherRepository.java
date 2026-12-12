package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Publisher;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PublisherRepository
        extends JpaRepository<Publisher, Long> {

    // 1. 출판사 이름으로 조회
    Optional<Publisher> findByName(String name);

    // 2. 출판사와 소속 도서 함께 조회
    @Query("SELECT DISTINCT p FROM Publisher p " +
            "LEFT JOIN FETCH p.books " +
            "WHERE p.id = :id")
    Optional<Publisher> findByIdWithBooks(
            @Param("id") Long id);

    // 3. 출판사 이름 중복 검사
    boolean existsByName(String name);
}