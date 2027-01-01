package com.coffeejjang.banner;

import jakarta.persistence.*;

/** 홈 메인 배너 한 장. 안 쓰는 배너는 삭제하지 않고 숨긴다 (설계 결정 ⑮). */
@Entity
public class Banner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String imageUrl;

    /** 눌렀을 때 갈 주소. 없으면 눌러도 이동하지 않는다 */
    @Column(length = 255)
    private String linkUrl;

    /** 사진 설명 (화면을 읽어 주는 프로그램용) */
    @Column(nullable = false, length = 100)
    private String altText;

    private boolean visible;

    private int sortOrder;

    protected Banner() {}

    public Banner(String imageUrl, String linkUrl, String altText, boolean visible, int sortOrder) {
        this.imageUrl = imageUrl;
        update(linkUrl, altText, visible, sortOrder);
    }

    public void update(String linkUrl, String altText, boolean visible, int sortOrder) {
        this.linkUrl = linkUrl;
        this.altText = altText;
        this.visible = visible;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public String getImageUrl() { return imageUrl; }
    public String getLinkUrl() { return linkUrl; }
    public String getAltText() { return altText; }
    public boolean isVisible() { return visible; }
    public int getSortOrder() { return sortOrder; }
}
