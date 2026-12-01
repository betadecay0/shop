package com.coffeejjang.inquiry;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/**
 * 문의 첨부파일. (설계 결정 ⑨)
 * - inquiry_id: 항상 있음. 본문 첨부든 댓글 첨부든 글 단위로 한 번에 조회하기 위해 (의도적 반정규화)
 * - comment_id: 댓글에 붙인 파일이면 있고, 본문에 붙인 파일이면 NULL
 * 정합성: 댓글 첨부는 forComment() 에서 inquiry 를 댓글의 부모 글로 자동 설정한다.
 */
@Entity
public class InquiryAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inquiry_id")
    private Inquiry inquiry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    private InquiryComment comment;

    /** 손님이 올린 원래 파일명 (화면 표시/다운로드용) */
    @Column(nullable = false)
    private String originalName;

    /** 서버에 저장된 파일명 (UUID). 원래 파일명으로 저장하면 덮어쓰기·경로 조작 위험 */
    @Column(nullable = false, unique = true, length = 100)
    private String storedName;

    @Column(nullable = false, length = 100)
    private String contentType;

    private long size;

    private LocalDateTime createdAt = LocalDateTime.now();

    protected InquiryAttachment() {}

    private InquiryAttachment(Inquiry inquiry, InquiryComment comment, StoredFile file) {
        this.inquiry = inquiry;
        this.comment = comment;
        this.originalName = file.originalName();
        this.storedName = file.storedName();
        this.contentType = file.contentType();
        this.size = file.size();
    }

    static InquiryAttachment forInquiry(Inquiry inquiry, StoredFile file) {
        return new InquiryAttachment(inquiry, null, file);
    }

    static InquiryAttachment forComment(InquiryComment comment, StoredFile file) {
        return new InquiryAttachment(comment.getInquiry(), comment, file);
    }

    public Long getId() { return id; }
    public Inquiry getInquiry() { return inquiry; }
    public InquiryComment getComment() { return comment; }
    public String getOriginalName() { return originalName; }
    public String getStoredName() { return storedName; }
    public String getContentType() { return contentType; }
    public long getSize() { return size; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
