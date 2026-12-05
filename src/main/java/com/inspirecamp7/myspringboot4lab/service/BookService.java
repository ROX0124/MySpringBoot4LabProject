package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    // 도서 등록
    @Transactional
    public BookDTO.BookResponse createBook(
            BookDTO.BookCreateRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(
                    "이미 등록된 ISBN입니다: " + request.getIsbn(),
                    HttpStatus.CONFLICT
            );
        }
        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .build();
        Book savedBook = bookRepository.save(book);
        return BookDTO.BookResponse.fromEntity(savedBook);
    }

    // 전체 도서 조회
    public List<BookDTO.BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(BookDTO.BookResponse::fromEntity)
                .toList();
    }

    // ID로 도서 조회
    public BookDTO.BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));
        return BookDTO.BookResponse.fromEntity(book);
    }

    // ISBN으로 도서 조회
    public BookDTO.BookResponse getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with isbn: " + isbn,
                        HttpStatus.NOT_FOUND
                ));
        return BookDTO.BookResponse.fromEntity(book);
    }

    // 도서 정보 수정
    @Transactional
    public BookDTO.BookResponse updateBook(
            Long id, BookDTO.BookUpdateRequest request) {

        // 1. 수정할 도서 조회
        Book existBook = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));
        // 2. 제목 수정
        if (request.getTitle() != null) {
            existBook.setTitle(request.getTitle());
        }
        // 3. 저자 수정
        if (request.getAuthor() != null) {
            existBook.setAuthor(request.getAuthor());
        }
        // 4. 가격 수정
        if (request.getPrice() != null) {
            existBook.setPrice(request.getPrice());
        }
        // 5. 출판일 수정
        if (request.getPublishDate() != null) {
            existBook.setPublishDate(request.getPublishDate());
        }
        // 6. 응답 DTO 반환
        return BookDTO.BookResponse.fromEntity(existBook);
    }
    // 도서 삭제
    @Transactional
    public void deleteBook(Long id) {
        // 1. 삭제할 도서 조회
        Book existBook = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));
        // 2. 도서 삭제
        bookRepository.delete(existBook);
    }
}