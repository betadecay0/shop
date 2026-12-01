package com.coffeejjang.inquiry;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/** 문의글의 댓글. 손님(GUEST)과 관리자(ADMIN)가 주고받는다. (설계 결정 ⑧) */
@Entity
public class InquiryComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 부모 문의글 (FK) */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inquiry_id")
    private Inquiry inquiry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private WriterType writerType;

    @Column(nullable = false, length = 50)
    private String writerName;

    @Lob
    @Column(nullable = false)
    private String content;

    private LocalDateTime createdAt = LocalDateTime.now();

    protected InquiryComment() {}

    InquiryComment(Inquiry inquiry, WriterType writerType, String writerName, String content) {
        this.inquiry = inquiry;
        this.writerType = writerType;
        this.writerName = writerName;
        this.content = content;
    }

    public Long getId() { return id; }
    public Inquiry getInquiry() { return inquiry; }
    public WriterType getWriterType() { return writerType; }
    public String getWriterName() { return writerName; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
