package com.inspirecamp7.myspringboot4lab.controller;

import com.inspirecamp7.myspringboot4lab.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.service.BookService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    // 1. 도서 및 상세 정보 등록
    @PostMapping
    public ResponseEntity<BookDTO.Response> createBook(
            @Valid @RequestBody BookDTO.Request request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bookService.createBook(request));
    }

    // 2. 전체 도서 조회
    @GetMapping
    public ResponseEntity<List<BookDTO.Response>> getAllBooks() {

        return ResponseEntity.ok(
                bookService.getAllBooksWithDetail()
        );
    }

    // 3. ID로 도서 조회
    @GetMapping("/{id}")
    public ResponseEntity<BookDTO.Response> getBookById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bookService.getBookByIdWithDetail(id)
        );
    }

    // 4. ISBN으로 도서 조회
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookDTO.Response> getBookByIsbn(
            @PathVariable String isbn) {

        return ResponseEntity.ok(
                bookService.getBookByIsbnWithDetail(isbn)
        );
    }

    // 5. 저자명으로 도서 검색
    @GetMapping("/search/author")
    public ResponseEntity<List<BookDTO.Response>> searchBooksByAuthor(
            @RequestParam String author) {

        return ResponseEntity.ok(
                bookService.searchBooksByAuthor(author)
        );
    }

    // 6. 제목으로 도서 검색
    @GetMapping("/search/title")
    public ResponseEntity<List<BookDTO.Response>> searchBooksByTitle(
            @RequestParam String title) {

        return ResponseEntity.ok(
                bookService.searchBooksByTitle(title)
        );
    }

    // 7. 도서 및 상세 정보 전체 수정
    @PutMapping("/{id}")
    public ResponseEntity<BookDTO.Response> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookDTO.Request request) {

        return ResponseEntity.ok(
                bookService.updateBook(id, request)
        );
    }

    // 8. 도서 및 상세 정보 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id) {

        bookService.deleteBook(id);

        return ResponseEntity.noContent().build();
    }
}