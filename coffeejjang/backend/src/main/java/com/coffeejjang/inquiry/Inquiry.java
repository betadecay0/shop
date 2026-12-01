package com.coffeejjang.inquiry;

import java.time.LocalDateTime;

import com.coffeejjang.machine.Machine;
import com.coffeejjang.member.Member;
import com.coffeejjang.product.Product;

import jakarta.persistence.*;

/**
 * 문의 (임대 / 대량구매 / AS / 상품문의). 입력 항목이 같아서 한 테이블 + type 으로 구분. (설계 결정 ②)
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

    @Lob
    private String adminMemo;

    private LocalDateTime createdAt = LocalDateTime.now();

    protected Inquiry() {}

    public Inquiry(InquiryType type, Member member, Machine machine, Product product, String name, String phone,
                   String email, String company, String region, String dailyCups, String content,
                   boolean privacyAgreed) {
        this.type = type;
        this.member = member;
        this.machine = machine;
        this.product = product;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.company = company;
        this.region = region;
        this.dailyCups = dailyCups;
        this.content = content;
        this.privacyAgreed = privacyAgreed;
    }

    public Long getId() { return id; }
    public InquiryType getType() { return type; }
    public Member getMember() { return member; }
    public Machine getMachine() { return machine; }
    public Product getProduct() { return product; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
}
