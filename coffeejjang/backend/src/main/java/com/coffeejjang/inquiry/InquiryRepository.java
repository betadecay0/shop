package com.coffeejjang.inquiry;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    /** 게시판 목록 (최신순) */
    Page<Inquiry> findAllByOrderByIdDesc(Pageable pageable);

    /** 상세: 댓글까지 함께 (첨부파일은 batch fetch 로 한 번에) */
    @EntityGraph(attributePaths = {"comments", "machine", "product"})
    Optional<Inquiry> findWithCommentsById(Long id);
}
