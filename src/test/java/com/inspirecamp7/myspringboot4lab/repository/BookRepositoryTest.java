package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("prod")
@Transactional
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private PublisherRepository publisherRepository;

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
                .author("Craig Walls")
                .isbn(createIsbn())
                .price(45000)
                .publishDate(LocalDate.of(2016, 1, 30))
                .build();

        // 출판사 연관관계 설정
        book.setPublisher(publisher);

        return bookRepository.save(book);
    }

    // 1. 출판사별 도서 조회
    @Test
    void testFindByPublisherId() {

        Publisher publisher = createPublisher();

        createBook(publisher, "Spring Boot in Action");
        createBook(publisher, "Kotlin in Action");

        entityManager.flush();
        entityManager.clear();

        List<Book> books = bookRepository
                .findByPublisherId(publisher.getId());

        assertEquals(2, books.size());

        assertTrue(
                books.stream().allMatch(book ->
                        publisher.getId().equals(
                                book.getPublisher().getId()
                        ))
        );
    }

    // 2. 출판사별 도서 수 조회
    @Test
    void testCountByPublisherId() {

        Publisher publisher = createPublisher();

        createBook(publisher, "Spring Boot in Action");
        createBook(publisher, "Kotlin in Action");

        entityManager.flush();
        entityManager.clear();

        Long count = bookRepository
                .countByPublisherId(publisher.getId());

        assertEquals(2L, count);
    }

    // 3. Book, BookDetail, Publisher 동시 조회
    @Test
    void testFindByIdWithAllDetails() {

        Publisher publisher = createPublisher();

        Book book = createBook(
                publisher,
                "Spring Boot in Action"
        );

        BookDetail detail = BookDetail.builder()
                .description("Spring Boot Guide")
                .language("English")
                .pageCount(264)
                .publisher(publisher.getName())
                .edition("1st Edition")
                .build();

        book.setBookDetail(detail);

        entityManager.flush();
        entityManager.clear();

        Book foundBook = bookRepository
                .findByIdWithAllDetails(book.getId())
                .orElseThrow();

        assertNotNull(foundBook.getPublisher());
        assertNotNull(foundBook.getBookDetail());

        assertEquals(
                publisher.getId(),
                foundBook.getPublisher().getId()
        );

        assertEquals(
                264,
                foundBook.getBookDetail().getPageCount()
        );
    }

    // 4. 대소문자를 구분하지 않는 검색
    @Test
    void testSearchIgnoreCase() {

        Publisher publisher = createPublisher();

        Book book = createBook(
                publisher,
                "Spring Boot in Action"
        );

        entityManager.flush();
        entityManager.clear();

        List<Book> authorBooks = bookRepository
                .findByAuthorContainingIgnoreCase("CRAIG");

        List<Book> titleBooks = bookRepository
                .findByTitleContainingIgnoreCase("spring");

        assertTrue(
                authorBooks.stream().anyMatch(item ->
                        item.getId().equals(book.getId()))
        );

        assertTrue(
                titleBooks.stream().anyMatch(item ->
                        item.getId().equals(book.getId()))
        );
    }

    // 5. 도서의 출판사 변경
    @Test
    void testChangePublisher() {

        Publisher oldPublisher = createPublisher();
        Publisher newPublisher = createPublisher();

        Book book = createBook(
                oldPublisher,
                "Spring Boot in Action"
        );

        // 출판사 변경
        book.setPublisher(newPublisher);

        // 양방향 객체 참조 확인
        assertFalse(oldPublisher.getBooks().contains(book));
        assertTrue(newPublisher.getBooks().contains(book));

        entityManager.flush();
        entityManager.clear();

        Book foundBook = bookRepository
                .findByIdWithAllDetails(book.getId())
                .orElseThrow();

        assertEquals(
                newPublisher.getId(),
                foundBook.getPublisher().getId()
        );

        assertEquals(
                0L,
                bookRepository.countByPublisherId(
                        oldPublisher.getId()
                )
        );

        assertEquals(
                1L,
                bookRepository.countByPublisherId(
                        newPublisher.getId()
                )
        );
    }
}