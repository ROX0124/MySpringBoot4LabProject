package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.repository.PublisherRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final PublisherRepository publisherRepository;


    // ==========================================
    // 공통 메서드
    // ==========================================

    // 출판사 존재 여부 검증
    private Publisher findPublisher(Long publisherId) {

        return publisherRepository.findById(publisherId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.PUBLISHER_NOT_FOUND,
                        publisherId
                ));
    }

    // ISBN 중복 검사
    private void validateIsbn(
            String isbn, Long currentBookId) {

        String normalizedIsbn = isbn.replace("-", "");

        boolean duplicate = bookRepository
                .findByNormalizedIsbn(normalizedIsbn)
                .stream()
                .anyMatch(book ->
                        !book.getId().equals(currentBookId));

        if (duplicate) {

            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE,
                    isbn
            );
        }
    }

    // Entity를 응답 DTO로 변환
    private BookDTO.Response toResponse(Book book) {

        Long bookCount = null;

        if (book.getPublisher() != null) {

            bookCount = bookRepository.countByPublisherId(
                    book.getPublisher().getId()
            );
        }

        return BookDTO.Response.fromEntity(book, bookCount);
    }


    // ==========================================
    // 제출 2-5: 조회 및 검색
    // ==========================================

    // 1. 전체 도서 조회
    public List<BookDTO.Response> getAllBooks() {

        return bookRepository.findAllWithAllDetails()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 2. ID로 도서 상세 조회
    public BookDTO.Response getBookById(Long id) {

        Book book = bookRepository
                .findByIdWithAllDetails(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.BOOK_NOT_FOUND,
                        id
                ));

        return toResponse(book);
    }

    // 3. ISBN으로 도서 조회
    public BookDTO.Response getBookByIsbn(String isbn) {

        String normalizedIsbn = isbn.replace("-", "");

        List<Book> books = bookRepository
                .findByNormalizedIsbn(normalizedIsbn);

        if (books.isEmpty()) {

            throw new BusinessException(
                    ErrorCode.BOOK_ISBN_NOT_FOUND,
                    isbn
            );
        }

        if (books.size() > 1) {

            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE,
                    isbn
            );
        }

        return getBookById(books.get(0).getId());
    }

    // 4. 저자명 검색
    public List<BookDTO.Response> getBooksByAuthor(
            String author) {

        return bookRepository
                .findByAuthorContainingIgnoreCase(author)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 5. 제목 검색
    public List<BookDTO.Response> getBooksByTitle(
            String title) {

        return bookRepository
                .findByTitleContainingIgnoreCase(title)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 6. 출판사별 도서 조회
    public List<BookDTO.Response> getBooksByPublisherId(
            Long publisherId) {

        // 출판사 존재 여부 검증
        findPublisher(publisherId);

        // 출판사별 도서 목록 조회
        return bookRepository
                .findByPublisherId(publisherId)
                .stream()
                .map(this::toResponse)
                .toList();
    }


    // ==========================================
    // 제출 2-5: 도서 등록
    // ==========================================

    // 7. 도서 및 상세 정보 등록
    @Transactional
    public BookDTO.Response createBook(
            BookDTO.Request request) {

        // 출판사 존재 여부 검증
        Publisher publisher =
                findPublisher(request.getPublisherId());

        // ISBN 중복 검사
        validateIsbn(request.getIsbn(), null);

        // Book Entity 생성
        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .build();

        // Publisher 연관관계 설정
        book.setPublisher(publisher);

        // 상세 정보가 존재하는 경우
        if (request.getDetailRequest() != null) {

            BookDTO.BookDetailDTO detailRequest =
                    request.getDetailRequest();

            BookDetail bookDetail = BookDetail.builder()
                    .description(detailRequest.getDescription())
                    .language(detailRequest.getLanguage())
                    .pageCount(detailRequest.getPageCount())
                    .publisher(detailRequest.getPublisher())
                    .coverImageUrl(detailRequest.getCoverImageUrl())
                    .edition(detailRequest.getEdition())
                    .build();

            book.setBookDetail(bookDetail);
        }

        // Book 및 BookDetail 저장
        Book savedBook = bookRepository.saveAndFlush(book);

        // 응답 DTO 변환
        return toResponse(savedBook);
    }


    // ==========================================
    // 제출 2-5: 도서 수정
    // ==========================================

    // 8. 도서 및 상세 정보 수정
    @Transactional
    public BookDTO.Response updateBook(
            Long id, BookDTO.Request request) {

        // 기존 도서 및 연관 정보 조회
        Book book = bookRepository
                .findByIdWithAllDetails(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.BOOK_NOT_FOUND,
                        id
                ));

        // 출판사 존재 여부 검증
        Publisher publisher =
                findPublisher(request.getPublisherId());

        // 자기 자신을 제외한 ISBN 중복 검사
        validateIsbn(request.getIsbn(), id);

        // Book 기본 정보 수정
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setPublishDate(request.getPublishDate());

        // 출판사 변경
        book.setPublisher(publisher);

        // 상세 정보 요청 확인
        if (request.getDetailRequest() != null) {

            BookDTO.BookDetailDTO detailRequest =
                    request.getDetailRequest();

            BookDetail bookDetail = book.getBookDetail();

            // 기존 상세 정보가 없으면 생성
            if (bookDetail == null) {

                bookDetail = new BookDetail();

                book.setBookDetail(bookDetail);
            }

            // 상세 정보 수정
            bookDetail.setDescription(
                    detailRequest.getDescription()
            );

            bookDetail.setLanguage(
                    detailRequest.getLanguage()
            );

            bookDetail.setPageCount(
                    detailRequest.getPageCount()
            );

            bookDetail.setPublisher(
                    detailRequest.getPublisher()
            );

            bookDetail.setCoverImageUrl(
                    detailRequest.getCoverImageUrl()
            );

            bookDetail.setEdition(
                    detailRequest.getEdition()
            );

        } else {

            // 상세 정보 요청이 없으면 기존 연결 제거
            book.setBookDetail(null);
        }

        // DB 동기화
        bookRepository.flush();

        // 응답 DTO 변환
        return toResponse(book);
    }


    // ==========================================
    // 제출 2-5: 도서 삭제
    // ==========================================

    // 9. 도서 및 상세 정보 삭제
    @Transactional
    public void deleteBook(Long id) {

        Book book = bookRepository
                .findByIdWithAllDetails(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.BOOK_NOT_FOUND,
                        id
                ));

        bookRepository.delete(book);
    }


    // ==========================================
    // 기존 Controller 호환용 메서드
    // STEP 17에서 정리 예정
    // ==========================================

    public List<BookDTO.Response> getAllBooksWithDetail() {

        return getAllBooks();
    }

    public BookDTO.Response getBookByIdWithDetail(Long id) {

        return getBookById(id);
    }

    public BookDTO.Response getBookByIsbnWithDetail(
            String isbn) {

        return getBookByIsbn(isbn);
    }

    public List<BookDTO.Response> searchBooksByAuthor(
            String author) {

        return getBooksByAuthor(author);
    }

    public List<BookDTO.Response> searchBooksByTitle(
            String title) {

        return getBooksByTitle(title);
    }
}