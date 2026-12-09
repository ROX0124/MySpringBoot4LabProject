package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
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

    // ==========================================
    // 제출 2-3 기존 메서드 (임시 유지)
    // ==========================================

    // 1. 기존 도서 등록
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

    // 2. 기존 전체 도서 조회
    public List<BookDTO.BookResponse> getAllBooks() {

        return bookRepository.findAll()
                .stream()
                .map(BookDTO.BookResponse::fromEntity)
                .toList();
    }

    // 3. 기존 ID로 도서 조회
    public BookDTO.BookResponse getBookById(Long id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));

        return BookDTO.BookResponse.fromEntity(book);
    }

    // 4. 기존 ISBN으로 도서 조회
    public BookDTO.BookResponse getBookByIsbn(String isbn) {

        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with isbn: " + isbn,
                        HttpStatus.NOT_FOUND
                ));

        return BookDTO.BookResponse.fromEntity(book);
    }

    // 5. 기존 도서 부분 수정
    @Transactional
    public BookDTO.BookResponse updateBook(
            Long id, BookDTO.BookUpdateRequest request) {

        Book existBook = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));

        if (request.getTitle() != null) {
            existBook.setTitle(request.getTitle());
        }

        if (request.getAuthor() != null) {
            existBook.setAuthor(request.getAuthor());
        }

        if (request.getPrice() != null) {
            existBook.setPrice(request.getPrice());
        }

        if (request.getPublishDate() != null) {
            existBook.setPublishDate(request.getPublishDate());
        }

        return BookDTO.BookResponse.fromEntity(existBook);
    }

    // 도서 및 상세 정보 삭제
    @Transactional
    public void deleteBook(Long id) {

        // 1. 기존 도서 및 상세 정보 조회
        Book book = bookRepository
                .findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));

        // 2. Book과 BookDetail 삭제
        bookRepository.delete(book);
    }


    // ==========================================
    // 제출 2-4 신규 메서드
    // ==========================================

    // 7. 도서 및 상세 정보 등록 (STEP 10)
    @Transactional
    public BookDTO.Response createBook(
            BookDTO.Request request) {

        // ISBN 중복 검사
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(
                    "이미 등록된 ISBN입니다: " + request.getIsbn(),
                    HttpStatus.CONFLICT
            );
        }

        // Book Entity 생성
        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .build();

        // 상세 정보가 존재하는 경우
        if (request.getDetailRequest() != null) {

            BookDTO.BookDetailDTO detailRequest =
                    request.getDetailRequest();

            // BookDetail Entity 생성
            BookDetail bookDetail = BookDetail.builder()
                    .description(detailRequest.getDescription())
                    .language(detailRequest.getLanguage())
                    .pageCount(detailRequest.getPageCount())
                    .publisher(detailRequest.getPublisher())
                    .coverImageUrl(detailRequest.getCoverImageUrl())
                    .edition(detailRequest.getEdition())
                    .build();

            // 양방향 연관관계 설정
            book.setBookDetail(bookDetail);
        }

        // Cascade를 이용한 동시 저장
        Book savedBook = bookRepository.save(book);

        return BookDTO.Response.fromEntity(savedBook);
    }

    // 8. 전체 도서 및 상세 정보 조회 (STEP 11)
    public List<BookDTO.Response> getAllBooksWithDetail() {

        return bookRepository.findAllWithBookDetail()
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    // 9. ID로 도서 및 상세 정보 조회 (STEP 11)
    public BookDTO.Response getBookByIdWithDetail(Long id) {

        Book book = bookRepository
                .findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));

        return BookDTO.Response.fromEntity(book);
    }

    // 10. ISBN으로 도서 및 상세 정보 조회 (STEP 11)
    public BookDTO.Response getBookByIsbnWithDetail(String isbn) {

        Book book = bookRepository
                .findByIsbnWithBookDetail(isbn)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with isbn: " + isbn,
                        HttpStatus.NOT_FOUND
                ));

        return BookDTO.Response.fromEntity(book);
    }

    // 11. 저자명으로 도서 검색 (STEP 11)
    public List<BookDTO.Response> searchBooksByAuthor(
            String author) {

        return bookRepository.findByAuthorContaining(author)
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    // 12. 제목으로 도서 검색 (STEP 11)
    public List<BookDTO.Response> searchBooksByTitle(
            String title) {

        return bookRepository.findByTitleContaining(title)
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }
    @Transactional
    public BookDTO.Response updateBook(
            Long id, BookDTO.Request request) {

        // 1. 기존 도서 및 상세 정보 조회
        Book book = bookRepository
                .findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(
                        "Book not found with id: " + id,
                        HttpStatus.NOT_FOUND
                ));

        // 2. ISBN 변경 및 중복 검사
        if (!book.getIsbn().equals(request.getIsbn())
                && bookRepository.existsByIsbn(request.getIsbn())) {

            throw new BusinessException(
                    "이미 등록된 ISBN입니다: " + request.getIsbn(),
                    HttpStatus.CONFLICT
            );
        }

        // 3. Book 기본 정보 수정
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setPublishDate(request.getPublishDate());

        // 4. 상세 정보 요청 확인
        if (request.getDetailRequest() != null) {

            BookDTO.BookDetailDTO detailRequest =
                    request.getDetailRequest();

            // 기존 상세 정보 조회
            BookDetail bookDetail = book.getBookDetail();

            // 5. 상세 정보가 없는 경우 새로 생성
            if (bookDetail == null) {

                bookDetail = new BookDetail();

                book.setBookDetail(bookDetail);
            }

            // 6. 상세 정보 수정
            bookDetail.setDescription(detailRequest.getDescription());
            bookDetail.setLanguage(detailRequest.getLanguage());
            bookDetail.setPageCount(detailRequest.getPageCount());
            bookDetail.setPublisher(detailRequest.getPublisher());
            bookDetail.setCoverImageUrl(detailRequest.getCoverImageUrl());
            bookDetail.setEdition(detailRequest.getEdition());

        } else {

            // 7. 전체 수정 요청에 상세 정보가 없으면 연결 제거
            book.setBookDetail(null);
        }

        // 8. DB 동기화
        bookRepository.flush();

        // 9. 응답 DTO 변환
        return BookDTO.Response.fromEntity(book);
    }
}