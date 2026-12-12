package com.inspirecamp7.myspringboot4lab.runner;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;

import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.repository.PublisherRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@Profile("prod")
@ConditionalOnProperty(
        name = "lab.seed.enabled",
        havingValue = "true"
)
public class BookDataInitRunner implements CommandLineRunner {

    private final PublisherRepository publisherRepository;
    private final BookRepository bookRepository;

    @Override
    @Transactional
    public void run(String... args) {

        log.info("===== 샘플 데이터 생성 시작 =====");

        // ==========================================
        // 1. 출판사 데이터 생성
        // ==========================================

        Publisher penguin = createPublisher(
                "Penguin Random House",
                LocalDate.of(2013, 7, 1),
                "1745 Broadway, New York, NY 10019"
        );

        Publisher oreilly = createPublisher(
                "O'Reilly Media",
                LocalDate.of(1978, 1, 1),
                "1005 Gravenstein Highway North, Sebastopol, CA 95472"
        );

        Publisher prenticeHall = createPublisher(
                "Prentice Hall",
                LocalDate.of(1913, 1, 1),
                "Old Tappan, NJ"
        );

        Publisher manning = createPublisher(
                "Manning Publications",
                LocalDate.of(1993, 1, 1),
                "20 Baldwin Road, PO Box 761, Shelter Island, NY 11964"
        );


        // ==========================================
        // 2. O'Reilly Media 도서 생성
        // ==========================================

        createBook(
                oreilly,
                "Effective Java",
                "Joshua Bloch",
                "978-0134685991",
                38000,
                LocalDate.of(2018, 1, 6),
                createDetail(
                        "A comprehensive guide to the Java programming language and its core libraries",
                        416,
                        "Addison-Wesley Professional",
                        "effective-java",
                        "3rd Edition"
                )
        );

        createBook(
                oreilly,
                "Java: The Complete Reference",
                "Herbert Schildt",
                "978-1260440232",
                45000,
                LocalDate.of(2017, 5, 26),
                createDetail(
                        "The definitive Java programming guide",
                        1368,
                        "McGraw-Hill Education",
                        "java-complete",
                        "11th Edition"
                )
        );


        // ==========================================
        // 3. Prentice Hall 도서 생성
        // ==========================================

        createBook(
                prenticeHall,
                "Clean Code",
                "Robert C. Martin",
                "978-0132350884",
                45000,
                LocalDate.of(2008, 8, 1),
                createDetail(
                        "A handbook of agile software craftsmanship",
                        464,
                        "Prentice Hall",
                        "clean-code",
                        "1st Edition"
                )
        );

        createBook(
                prenticeHall,
                "Design Patterns",
                "Erich Gamma",
                "978-0201633610",
                50000,
                LocalDate.of(1994, 10, 31),
                createDetail(
                        "Reusable object-oriented software patterns",
                        395,
                        "Addison-Wesley",
                        "design-patterns",
                        "1st Edition"
                )
        );


        // ==========================================
        // 4. Manning Publications 도서 생성
        // ==========================================

        createBook(
                manning,
                "Spring in Action",
                "Craig Walls",
                "978-1617297571",
                48000,
                LocalDate.of(2022, 3, 1),
                createDetail(
                        "A guide to the Spring Framework",
                        520,
                        "Manning Publications",
                        "spring-in-action",
                        "6th Edition"
                )
        );

        createBook(
                manning,
                "Java Persistence with Hibernate",
                "Christian Bauer",
                "978-1617290459",
                55000,
                LocalDate.of(2015, 10, 1),
                createDetail(
                        "A guide to Java persistence and Hibernate",
                        608,
                        "Manning Publications",
                        "java-persistence",
                        "2nd Edition"
                )
        );


        // ==========================================
        // 5. Penguin Random House 도서 생성
        // ==========================================

        createBook(
                penguin,
                "Atomic Habits",
                "James Clear",
                "978-0735211292",
                28000,
                LocalDate.of(2018, 10, 16),
                createDetail(
                        "A guide to building good habits",
                        320,
                        "Avery",
                        "atomic-habits",
                        "1st Edition"
                )
        );

        createBook(
                penguin,
                "The Pragmatic Programmer",
                "Andrew Hunt",
                "978-0135957059",
                42000,
                LocalDate.of(2019, 9, 13),
                createDetail(
                        "Practical advice for software developers",
                        352,
                        "Addison-Wesley",
                        "pragmatic-programmer",
                        "2nd Edition"
                )
        );

        bookRepository.flush();

        log.info("전체 출판사 수: {}", publisherRepository.count());
        log.info("전체 도서 수: {}", bookRepository.count());

        log.info("===== 샘플 데이터 생성 작업 완료 =====");
    }


    // ==========================================
    // 공통 메서드 1. 출판사 생성
    // ==========================================

    private Publisher createPublisher(
            String name,
            LocalDate establishedDate,
            String address) {

        return publisherRepository.findByName(name)
                .orElseGet(() -> {

                    Publisher publisher = Publisher.builder()
                            .name(name)
                            .establishedDate(establishedDate)
                            .address(address)
                            .build();

                    return publisherRepository.save(publisher);
                });
    }


    // ==========================================
    // 공통 메서드 2. 도서 생성
    // ==========================================

    private void createBook(
            Publisher publisher,
            String title,
            String author,
            String isbn,
            Integer price,
            LocalDate publishDate,
            BookDetail detail) {

        // 하이픈을 제거한 ISBN으로 중복 검사
        String normalizedIsbn = isbn.replace("-", "");

        List<Book> existingBooks =
                bookRepository.findByNormalizedIsbn(
                        normalizedIsbn
                );

        // 이미 중복 데이터가 여러 건 존재하는 경우
        if (existingBooks.size() > 1) {

            log.warn("중복 ISBN 데이터 존재: {}", isbn);

            return;
        }

        // 기존 도서가 존재하는 경우
        if (!existingBooks.isEmpty()) {

            Book existingBook = existingBooks.get(0);

            // 출판사가 없는 기존 도서만 연결
            if (existingBook.getPublisher() == null) {

                existingBook.setPublisher(publisher);

                log.info("기존 도서 출판사 연결: {}",
                        existingBook.getTitle());
            }

            // 기존 도서의 기본 정보와 상세 정보 유지
            return;
        }

        // 신규 Book Entity 생성
        Book book = Book.builder()
                .title(title)
                .author(author)
                .isbn(isbn)
                .price(price)
                .publishDate(publishDate)
                .build();

        // Publisher 연관관계 설정
        book.setPublisher(publisher);

        // BookDetail 연관관계 설정
        book.setBookDetail(detail);

        // Book 및 BookDetail 저장
        bookRepository.saveAndFlush(book);

        log.info("도서 등록 완료: {}", title);
    }


    // ==========================================
    // 공통 메서드 3. 도서 상세 정보 생성
    // ==========================================

    private BookDetail createDetail(
            String description,
            Integer pageCount,
            String publisherName,
            String imageName,
            String edition) {

        return BookDetail.builder()
                .description(description)
                .language("English")
                .pageCount(pageCount)
                .publisher(publisherName)
                .coverImageUrl(
                        "https://example.com/" + imageName + ".jpg"
                )
                .edition(edition)
                .build();
    }
}