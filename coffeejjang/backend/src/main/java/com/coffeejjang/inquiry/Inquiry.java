package com.coffeejjang.inquiry;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.coffeejjang.machine.Machine;
import com.coffeejjang.member.Member;
import com.coffeejjang.product.Product;

import jakarta.persistence.*;

/**
 * 1:1 문의글 (임대 / 대량구매 / AS / 상품문의). 한 테이블 + type 으로 구분. (설계 결정 ②)
 * 전부 비밀글이고, 비회원은 글 비밀번호로 조회한다. (설계 결정 ⑩)
 * 댓글(InquiryComment)과 첨부파일(InquiryAttachment)이 자식으로 붙는다. (설계 결정 ⑧ ⑨)
 */
@Entity
public class Inquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InquiryType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    /** 임대문의일 때 관심 머신 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id")
    private Machine machine;

    /** 상품문의일 때 대상 상품 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false, length = 100)
    private String title;

    /** 비회원 글 비밀번호 (BCrypt 해시) */
    private String password;

    @Column(nullable = false, length = 50)
    private String name;
    @Column(nullable = false, length = 20)
    private String phone;
    @Column(length = 100)
    private String email;

    /** 상호/기관명 (임대·대량구매) */
    @Column(length = 100)
    private String company;
    /** 설치 지역 (임대) */
    @Column(length = 50)
    private String region;
    /** 하루 예상 사용량 (임대) */
    @Column(length = 20)
    private String dailyCups;

    @Lob
    private String content;

    private boolean privacyAgreed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InquiryStatus status = InquiryStatus.RECEIVED;

    /** 관리자 내부 메모 (손님에게 안 보임) */
    @Lob
    private String adminMemo;

    @OneToMany(mappedBy = "inquiry", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<InquiryComment> comments = new ArrayList<>();

    /** 본문 + 댓글의 첨부파일 전부 (설계 결정 ⑨: inquiry_id 로 한 번에 조회) */
    @OneToMany(mappedBy = "inquiry", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<InquiryAttachment> attachments = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();

    protected Inquiry() {}

    public Inquiry(InquiryType type, Member member, Machine machine, Product product, String title, String password,
                   String name, String phone, String email, String company, String region, String dailyCups,
                   String content, boolean privacyAgreed) {
        this.type = type;
        this.member = member;
        this.machine = machine;
        this.product = product;
        this.title = title;
        this.password = password;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.company = company;
        this.region = region;
        this.dailyCups = dailyCups;
        this.content = content;
        this.privacyAgreed = privacyAgreed;
    }

    /**
     * 댓글 추가. 관리자가 답하면 "답변완료", 손님이 다시 물으면 "답변대기"로 상태가 바뀐다.
     */
    public InquiryComment addComment(WriterType writerType, String writerName, String content) {
        InquiryComment comment = new InquiryComment(this, writerType, writerName, content);
        comments.add(comment);
        this.status = writerType == WriterType.ADMIN ? InquiryStatus.DONE : InquiryStatus.RECEIVED;
        return comment;
    }

    /** 관리자가 상태를 직접 바꿀 때 (예: 전화로 처리 완료) */
    public void changeStatus(InquiryStatus status) {
        this.status = status;
    }

    public void updateAdminMemo(String adminMemo) {
        this.adminMemo = adminMemo;
    }

    /** 본문 첨부 */
    public InquiryAttachment attach(StoredFile file) {
        InquiryAttachment a = InquiryAttachment.forInquiry(this, file);
        attachments.add(a);
        return a;
    }

    /** 댓글 첨부. inquiry_id 는 댓글의 부모 글에서 자동으로 채워진다 (반정규화 정합성 보장) */
    public InquiryAttachment attach(InquiryComment comment, StoredFile file) {
        if (comment.getInquiry() != this) {
            throw new IllegalArgumentException("다른 문의글의 댓글입니다");
        }
        InquiryAttachment a = InquiryAttachment.forComment(comment, file);
        attachments.add(a);
        return a;
    }

    public List<InquiryAttachment> bodyAttachments() {
        return attachments.stream().filter(a -> a.getComment() == null).toList();
    }

    public List<InquiryAttachment> attachmentsOf(InquiryComment comment) {
        return attachments.stream().filter(a -> a.getComment() == comment).toList();
    }

    public Long getId() { return id; }
    public InquiryType getType() { return type; }
    public Member getMember() { return member; }
    public Machine getMachine() { return machine; }
    public Product getProduct() { return product; }
    public String getTitle() { return title; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getCompany() { return company; }
    public String getRegion() { return region; }
    public String getDailyCups() { return dailyCups; }
    public String getContent() { return content; }
    public boolean isPrivacyAgreed() { return privacyAgreed; }
    public InquiryStatus getStatus() { return status; }
    public String getAdminMemo() { return adminMemo; }
    public List<InquiryComment> getComments() { return comments; }
    public List<InquiryAttachment> getAttachments() { return attachments; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
