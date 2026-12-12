package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("prod")
@Transactional
class PublisherRepositoryTest {

    @Autowired
    private PublisherRepository publisherRepository;

    @Autowired
    private BookRepository bookRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // 공통 출판사 생성
    private Publisher createPublisher() {

        Publisher publisher = Publisher.builder()
                .name("Test Publisher " + UUID.randomUUID())
                .establishedDate(LocalDate.of(1993, 1, 1))
                .address("Test Address")
                .build();

        return publisherRepository.save(publisher);
    }

    // 테스트용 ISBN 생성
    private String createIsbn() {

        String isbn;

        do {
            isbn = String.format(
                    Locale.ROOT,
                    "978%010d",
                    ThreadLocalRandom.current()
                            .nextLong(10_000_000_000L)
            );
        } while (bookRepository.existsByIsbn(isbn));

        return isbn;
    }

    // 공통 도서 생성
    private Book createBook(
            Publisher publisher, String title) {

        Book book = Book.builder()
                .title(title)
                .author("Test Author")
                .isbn(createIsbn())
                .price(30000)
                .publishDate(LocalDate.of(2025, 1, 1))
                .build();

        book.setPublisher(publisher);

        return bookRepository.save(book);
    }

    // 1. 출판사 등록 테스트
    @Test
    void testCreatePublisher() {

        Publisher publisher = createPublisher();

        entityManager.flush();
        entityManager.clear();

        Publisher foundPublisher = publisherRepository
                .findById(publisher.getId())
                .orElseThrow();

        assertNotNull(foundPublisher.getId());

        assertEquals(
                publisher.getName(),
                foundPublisher.getName()
        );

        assertEquals(
                "Test Address",
                foundPublisher.getAddress()
        );
    }

    // 2. 출판사 이름으로 조회 및 중복 확인
    @Test
    void testFindByName() {

        Publisher publisher = createPublisher();

        entityManager.flush();
        entityManager.clear();

        Publisher foundPublisher = publisherRepository
                .findByName(publisher.getName())
                .orElseThrow();

        assertEquals(
                publisher.getId(),
                foundPublisher.getId()
        );

        assertTrue(
                publisherRepository.existsByName(
                        publisher.getName()
                )
        );
    }

    // 3. 출판사와 소속 도서 함께 조회
    @Test
    void testFindByIdWithBooks() {

        Publisher publisher = createPublisher();

        createBook(publisher, "Spring Boot in Action");
        createBook(publisher, "Kotlin in Action");

        entityManager.flush();
        entityManager.clear();

        Publisher foundPublisher = publisherRepository
                .findByIdWithBooks(publisher.getId())
                .orElseThrow();

        assertEquals(
                2,
                foundPublisher.getBooks().size()
        );

        assertTrue(
                foundPublisher.getBooks()
                        .stream()
                        .anyMatch(book ->
                                book.getTitle().equals(
                                        "Spring Boot in Action"
                                ))
        );
    }

    // 4. 도서가 없는 출판사 조회
    @Test
    void testFindPublisherWithoutBooks() {

        Publisher publisher = createPublisher();

        entityManager.flush();
        entityManager.clear();

        Publisher foundPublisher = publisherRepository
                .findByIdWithBooks(publisher.getId())
                .orElseThrow();

        assertTrue(foundPublisher.getBooks().isEmpty());
    }
}