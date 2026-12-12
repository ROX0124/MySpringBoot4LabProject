package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.dto.PublisherDTO;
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
public class PublisherService {

    private final PublisherRepository publisherRepository;
    private final BookRepository bookRepository;

    // 1. 전체 출판사 조회
    public List<PublisherDTO.SimpleResponse> getAllPublishers() {

        return publisherRepository.findAll()
                .stream()
                .map(publisher -> {

                    Long bookCount = bookRepository
                            .countByPublisherId(publisher.getId());

                    return PublisherDTO.SimpleResponse.fromEntity(
                            publisher,
                            bookCount
                    );
                })
                .toList();
    }

    // 2. ID로 출판사 상세 조회
    public PublisherDTO.Response getPublisherById(Long id) {

        Publisher publisher = publisherRepository
                .findByIdWithBooks(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.PUBLISHER_NOT_FOUND,
                        id
                ));

        return PublisherDTO.Response.fromEntity(publisher);
    }

    // 3. 이름으로 출판사 상세 조회
    public PublisherDTO.Response getPublisherByName(String name) {

        Publisher publisher = publisherRepository
                .findByName(name)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.PUBLISHER_NAME_NOT_FOUND,
                        name
                ));

        return PublisherDTO.Response.fromEntity(publisher);
    }

    // 4. 출판사 등록
    @Transactional
    public PublisherDTO.Response createPublisher(
            PublisherDTO.Request request) {

        // 출판사 이름 중복 검사
        if (publisherRepository.existsByName(request.getName())) {

            throw new BusinessException(
                    ErrorCode.PUBLISHER_DUPLICATE,
                    request.getName()
            );
        }

        // Publisher Entity 생성
        Publisher publisher = Publisher.builder()
                .name(request.getName())
                .establishedDate(request.getEstablishedDate())
                .address(request.getAddress())
                .build();

        // 데이터베이스 저장
        Publisher savedPublisher =
                publisherRepository.save(publisher);

        // 응답 DTO 변환
        return PublisherDTO.Response.fromEntity(savedPublisher);
    }

    // 5. 출판사 정보 수정
    @Transactional
    public PublisherDTO.Response updatePublisher(
            Long id, PublisherDTO.Request request) {

        // 기존 출판사 조회
        Publisher publisher = publisherRepository
                .findByIdWithBooks(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.PUBLISHER_NOT_FOUND,
                        id
                ));

        // 자기 자신을 제외한 이름 중복 검사
        publisherRepository.findByName(request.getName())
                .filter(existingPublisher ->
                        !existingPublisher.getId().equals(id))
                .ifPresent(existingPublisher -> {
                    throw new BusinessException(
                            ErrorCode.PUBLISHER_DUPLICATE,
                            request.getName()
                    );
                });

        // 출판사 정보 수정
        publisher.setName(request.getName());
        publisher.setEstablishedDate(request.getEstablishedDate());
        publisher.setAddress(request.getAddress());

        // DB 동기화
        publisherRepository.flush();

        // 응답 DTO 변환
        return PublisherDTO.Response.fromEntity(publisher);
    }

    // 6. 출판사 삭제
    @Transactional
    public void deletePublisher(Long id) {

        // 기존 출판사 조회
        Publisher publisher = publisherRepository
                .findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.PUBLISHER_NOT_FOUND,
                        id
                ));

        // 출판사에 등록된 도서 수 확인
        Long bookCount =
                bookRepository.countByPublisherId(id);

        // 등록된 도서가 있으면 삭제 거부
        if (bookCount > 0) {

            throw new BusinessException(
                    ErrorCode.PUBLISHER_HAS_BOOKS,
                    id,
                    bookCount
            );
        }

        // 출판사 삭제
        publisherRepository.delete(publisher);
    }
}