package com.inspirecamp7.myspringboot4lab.controller;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookRestController {

    private final BookRepository bookRepository;

    // 도서 등록
    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody Book book) {

        book.setId(null);

        Book savedBook = bookRepository.save(book);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedBook);
    }

    // 전체 도서 조회
    @GetMapping
    public List<Book> getAllBooks() {

        return bookRepository.findAll();
    }
    @GetMapping("/{id}")
    public ResponseEntity<Book> getUserById(@PathVariable Long id) {

        return bookRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/isbn/{isbn}/")
    public Book getUserByIsbn(@PathVariable String isbn) {

        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with isbn: " + isbn,
                        HttpStatus.NOT_FOUND
                ));
    }
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(
            @PathVariable Long id,
            @RequestBody Book book) {

        Book foundBook = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));

        foundBook.setTitle(book.getTitle());
        foundBook.setAuthor(book.getAuthor());
        foundBook.setIsbn(book.getIsbn());
        foundBook.setPrice(book.getPrice());
        foundBook.setPublishDate(book.getPublishDate());

        Book updatedBook = bookRepository.save(foundBook);

        return ResponseEntity.ok(updatedBook);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {

        Book foundBook = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));

        bookRepository.delete(foundBook);

        return ResponseEntity.noContent().build();
    }
}