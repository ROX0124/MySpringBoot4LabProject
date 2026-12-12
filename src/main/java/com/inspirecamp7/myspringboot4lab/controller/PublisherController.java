package com.inspirecamp7.myspringboot4lab.controller;

import com.inspirecamp7.myspringboot4lab.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.dto.PublisherDTO;
import com.inspirecamp7.myspringboot4lab.service.BookService;
import com.inspirecamp7.myspringboot4lab.service.PublisherService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {

    private final PublisherService publisherService;
    private final BookService bookService;

    // 1. 전체 출판사 조회
    @GetMapping
    public ResponseEntity<List<PublisherDTO.SimpleResponse>>
    getAllPublishers() {

        return ResponseEntity.ok(
                publisherService.getAllPublishers()
        );
    }

    // 2. ID로 출판사 상세 조회
    @GetMapping("/{id}")
    public ResponseEntity<PublisherDTO.Response>
    getPublisherById(@PathVariable Long id) {

        return ResponseEntity.ok(
                publisherService.getPublisherById(id)
        );
    }

    // 3. 이름으로 출판사 조회
    @GetMapping("/name/{name}")
    public ResponseEntity<PublisherDTO.Response>
    getPublisherByName(@PathVariable String name) {

        return ResponseEntity.ok(
                publisherService.getPublisherByName(name)
        );
    }

    // 4. 출판사별 도서 조회
    @GetMapping("/{id}/books")
    public ResponseEntity<List<BookDTO.Response>>
    getBooksByPublisherId(@PathVariable Long id) {

        return ResponseEntity.ok(
                bookService.getBooksByPublisherId(id)
        );
    }

    // 5. 출판사 등록
    @PostMapping
    public ResponseEntity<PublisherDTO.Response>
    createPublisher(
            @Valid @RequestBody PublisherDTO.Request request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        publisherService.createPublisher(request)
                );
    }

    // 6. 출판사 정보 수정
    @PutMapping("/{id}")
    public ResponseEntity<PublisherDTO.Response>
    updatePublisher(
            @PathVariable Long id,
            @Valid @RequestBody PublisherDTO.Request request) {

        return ResponseEntity.ok(
                publisherService.updatePublisher(id, request)
        );
    }

    // 7. 출판사 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>
    deletePublisher(@PathVariable Long id) {

        publisherService.deletePublisher(id);

        return ResponseEntity.noContent().build();
    }
}