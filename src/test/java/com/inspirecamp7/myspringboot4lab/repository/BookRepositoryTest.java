package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("prod")
@Transactional
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void testCreateBook() {

        // Given: 테스트에 사용할 도서 객체 생성
        Book book = Book.builder()
                .title("스프링 부트 입문")
                .author("홍길동")
                .isbn("9788956746425")
                .publishDate(LocalDate.of(2025, 5, 7))
                .price(30000)
                .build();

        // When: 데이터베이스에 도서 저장
        Book savedBook = bookRepository.saveAndFlush(book);

        entityManager.clear();

        // Then: 실제 DB에서 조회하여 결과 검증
        Book foundBook = bookRepository.findById(savedBook.getId())
                .orElseThrow();

        assertThat(savedBook.getId()).isNotNull();
        assertThat(foundBook.getTitle()).isEqualTo("스프링 부트 입문");
        assertThat(foundBook.getAuthor()).isEqualTo("홍길동");
        assertThat(foundBook.getIsbn()).isEqualTo("9788956746425");
        assertThat(foundBook.getPrice()).isEqualTo(30000);
        assertThat(foundBook.getPublishDate())
                .isEqualTo(LocalDate.of(2025, 5, 7));
    }

    @Test
    void testFindByIsbn() {

        // Given: 조회할 도서 데이터 준비
        Book book = Book.builder()
                .title("스프링 부트 입문")
                .author("홍길동")
                .isbn("9788956746425")
                .publishDate(LocalDate.of(2025, 5, 7))
                .price(30000)
                .build();

        bookRepository.saveAndFlush(book);
        entityManager.clear();

        // When: ISBN으로 도서 조회
        Book foundBook = bookRepository
                .findByIsbn("9788956746425")
                .orElseThrow();

        // Then: 조회 결과 검증
        assertThat(foundBook.getIsbn())
                .isEqualTo("9788956746425");

        assertThat(foundBook.getTitle())
                .isEqualTo("스프링 부트 입문");

        assertThat(foundBook.getAuthor())
                .isEqualTo("홍길동");
    }
    @Test
    void testFindByAuthor() {

        // Given: 테스트에 사용할 도서 생성
        Book book1 = Book.builder()
                .title("스프링 부트 입문")
                .author("홍길동")
                .isbn("9788956746425")
                .publishDate(LocalDate.of(2025, 5, 7))
                .price(30000)
                .build();

        Book book2 = Book.builder()
                .title("JPA 프로그래밍")
                .author("박둘리")
                .isbn("9788956746432")
                .publishDate(LocalDate.of(2025, 4, 30))
                .price(35000)
                .build();

        bookRepository.saveAllAndFlush(List.of(book1, book2));

        entityManager.clear();

        // When: 저자명으로 도서 조회
        List<Book> books = bookRepository.findByAuthor("홍길동");

        // Then: 조회 결과 검증
        assertThat(books).hasSize(1);

        assertThat(books.get(0).getAuthor())
                .isEqualTo("홍길동");

        assertThat(books.get(0).getTitle())
                .isEqualTo("스프링 부트 입문");
    }
    @Test
    void testUpdateBook() {

        // Given: 수정할 도서 데이터 생성 및 저장
        Book book = Book.builder()
                .title("스프링 부트 입문")
                .author("홍길동")
                .isbn("9788956746425")
                .publishDate(LocalDate.of(2025, 5, 7))
                .price(30000)
                .build();

        Book savedBook = bookRepository.saveAndFlush(book);

        entityManager.clear();

        // When: 기존 도서 조회 및 정보 수정
        Book foundBook = bookRepository
                .findById(savedBook.getId())
                .orElseThrow();

        foundBook.setTitle("스프링 부트 실전");
        foundBook.setPrice(40000);

        bookRepository.saveAndFlush(foundBook);

        entityManager.clear();

        // Then: 수정된 도서를 다시 조회하여 검증
        Book updatedBook = bookRepository
                .findById(savedBook.getId())
                .orElseThrow();

        assertThat(updatedBook.getTitle())
                .isEqualTo("스프링 부트 실전");

        assertThat(updatedBook.getPrice())
                .isEqualTo(40000);

        assertThat(updatedBook.getAuthor())
                .isEqualTo("홍길동");

        assertThat(updatedBook.getId())
                .isEqualTo(savedBook.getId());
    }
    @Test
    void testDeleteBook() {

        // Given: 삭제할 도서 생성 및 저장
        Book book = Book.builder()
                .title("스프링 부트 입문")
                .author("홍길동")
                .isbn("9788956746425")
                .publishDate(LocalDate.of(2025, 5, 7))
                .price(30000)
                .build();

        Book savedBook = bookRepository.saveAndFlush(book);

        Long bookId = savedBook.getId();

        entityManager.clear();

        // When: ID를 이용하여 도서 삭제
        bookRepository.deleteById(bookId);

        bookRepository.flush();

        entityManager.clear();

        // Then: 도서가 존재하지 않는지 검증
        assertThat(bookRepository.findById(bookId))
                .isEmpty();

        assertThat(bookRepository.findByIsbn("9788956746425"))
                .isEmpty();

        assertThat(bookRepository.existsById(bookId))
                .isFalse();
    }
}