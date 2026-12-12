package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;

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
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("prod")
@Transactional
class BookDetailRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookDetailRepository bookDetailRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // 공통 테스트 데이터 생성
    private Book createTestBook() {

        String isbn;

        do {
            isbn = String.format(
                    Locale.ROOT,
                    "978%010d",
                    ThreadLocalRandom.current()
                            .nextLong(10_000_000_000L)
            );
        } while (bookRepository.existsByIsbn(isbn));

        Book book = Book.builder()
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn(isbn)
                .price(45)
                .publishDate(LocalDate.of(2008, 8, 1))
                .build();

        BookDetail detail = BookDetail.builder()
                .description("A handbook of agile software craftsmanship")
                .language("English")
                .pageCount(464)
                .publisher("Prentice Hall")
                .coverImageUrl("https://example.com/cleancode.jpg")
                .edition("1st")
                .build();

        // 양방향 연관관계 설정
        book.setBookDetail(detail);

        // Book과 BookDetail 함께 저장
        Book savedBook = bookRepository.save(book);

        // DB 동기화 및 영속성 컨텍스트 초기화
        entityManager.flush();
        entityManager.clear();

        return savedBook;
    }

    // 1. Book과 BookDetail 동시 저장 테스트
    @Test
    void testCreateBookWithDetail() {

        Book savedBook = createTestBook();

        BookDetail detail = bookDetailRepository
                .findByBookId(savedBook.getId())
                .orElseThrow();

        assertNotNull(savedBook.getId());
        assertNotNull(detail.getId());

        assertEquals("English", detail.getLanguage());
        assertEquals(464, detail.getPageCount());

        assertEquals(
                savedBook.getId(),
                detail.getBook().getId()
        );
    }

    // 2. ID로 도서 및 상세 정보 조회 테스트
    @Test
    void testFindByIdWithBookDetail() {

        Book savedBook = createTestBook();

        Book foundBook = bookRepository
                .findByIdWithBookDetail(savedBook.getId())
                .orElseThrow();

        assertEquals("Clean Code", foundBook.getTitle());

        assertNotNull(foundBook.getBookDetail());

        assertEquals(
                "Prentice Hall",
                foundBook.getBookDetail().getPublisher()
        );

        assertEquals(
                464,
                foundBook.getBookDetail().getPageCount()
        );
    }

    // 3. ISBN으로 도서 및 상세 정보 조회 테스트
    @Test
    void testFindByIsbnWithBookDetail() {

        Book savedBook = createTestBook();

        Book foundBook = bookRepository
                .findByIsbnWithBookDetail(savedBook.getIsbn())
                .orElseThrow();

        assertEquals(
                savedBook.getIsbn(),
                foundBook.getIsbn()
        );

        assertEquals("Clean Code", foundBook.getTitle());

        assertNotNull(foundBook.getBookDetail());

        assertEquals(
                "English",
                foundBook.getBookDetail().getLanguage()
        );
    }

    // 4. 저자명으로 도서 조회 테스트
    @Test
    void testFindByAuthor() {

        Book savedBook = createTestBook();

        List<Book> books = bookRepository
                .findByAuthor("Robert C. Martin");

        assertFalse(books.isEmpty());

        assertTrue(
                books.stream()
                        .anyMatch(book ->
                                book.getId().equals(savedBook.getId()))
        );
    }

    // 5. 저자 및 제목 부분 검색 테스트
    @Test
    void testSearchBooks() {

        Book savedBook = createTestBook();

        List<Book> authorBooks = bookRepository
                .findByAuthorContaining("Robert");

        List<Book> titleBooks = bookRepository
                .findByTitleContaining("Clean");

        assertTrue(
                authorBooks.stream()
                        .anyMatch(book ->
                                book.getId().equals(savedBook.getId()))
        );

        assertTrue(
                titleBooks.stream()
                        .anyMatch(book ->
                                book.getId().equals(savedBook.getId()))
        );
    }

    // 6. BookDetailRepository 조회 테스트
    @Test
    void testBookDetailRepository() {

        Book savedBook = createTestBook();

        BookDetail detail = bookDetailRepository
                .findByBookId(savedBook.getId())
                .orElseThrow();

        entityManager.clear();

        BookDetail foundDetail = bookDetailRepository
                .findByIdWithBook(detail.getId())
                .orElseThrow();

        assertEquals(
                "Clean Code",
                foundDetail.getBook().getTitle()
        );

        List<BookDetail> details = bookDetailRepository
                .findByPublisher("Prentice Hall");

        assertTrue(
                details.stream()
                        .anyMatch(item ->
                                item.getId().equals(foundDetail.getId()))
        );
    }
}