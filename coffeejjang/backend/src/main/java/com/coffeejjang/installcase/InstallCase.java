package com.coffeejjang.installcase;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OrderColumn;

/**
 * 설치사례 게시글 (기존 사이트 '커피머신,추출기 설치사례' 게시판).
 * 글마다 매장 설치 사진. 초기 데이터는 기존 사이트 글 90건(seed/cases.json).
 */
@Entity
public class InstallCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    /** 본문 (기존 글은 사진만 있고 본문이 비어 있음) */
    @Lob
    private String content;

    @ElementCollection
    @CollectionTable(name = "install_case_image", joinColumns = @JoinColumn(name = "case_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "url", nullable = false, length = 255)
    private List<String> images = new ArrayList<>();

    /** 작성일 (기존 글은 기존 사이트 작성일 그대로) */
    @Column(nullable = false)
    private LocalDateTime postedAt;

    /** 기존 사이트 글 번호 (옮겨온 글만) */
    private Integer legacyIdx;

    protected InstallCase() {}

    public InstallCase(String title, String content, List<String> images, LocalDateTime postedAt, Integer legacyIdx) {
        this.title = title;
        this.content = content;
        this.images = new ArrayList<>(images);
        this.postedAt = postedAt;
        this.legacyIdx = legacyIdx;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public List<String> getImages() { return images; }
    public LocalDateTime getPostedAt() { return postedAt; }
    public Integer getLegacyIdx() { return legacyIdx; }
}
