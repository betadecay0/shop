package com.coffeejjang.machine;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

/**
 * 무상임대 커피머신. 판매하지 않으므로 가격/주문과 연결되지 않고 임대문의(Inquiry)로만 연결된다.
 * (설계 결정 ①)
 */
@Entity
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 255)
    private String summary;

    private String imageUrl;

    /** 특징 문구 목록 HTML (기존 사이트 상품 설명. 초기 데이터는 이스케이프해서 넣음) */
    @Lob
    private String detailHtml;

    /** [상세보기] 를 누르면 나오는 제품상세 이미지 경로 (기존 사이트 '제품상세보기') */
    @ElementCollection
    @CollectionTable(name = "machine_detail_image", joinColumns = @JoinColumn(name = "machine_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "url", nullable = false, length = 255)
    private List<String> detailImages = new ArrayList<>();

    private boolean visible = true;

    private int sortOrder;

    protected Machine() {}

    public Machine(String name, String summary, String imageUrl, boolean visible, int sortOrder) {
        this.name = name;
        this.summary = summary;
        this.imageUrl = imageUrl;
        this.visible = visible;
        this.sortOrder = sortOrder;
    }

    /** 관리자 수정 */
    public void update(String name, String summary, String detailHtml, int sortOrder) {
        this.name = name;
        this.summary = summary;
        this.detailHtml = detailHtml;
        this.sortOrder = sortOrder;
    }

    /** 상세보기 사진 추가 (뒤에 붙인다) */
    public void addDetailImages(List<String> urls) {
        detailImages.addAll(urls);
    }

    /** 상세보기 사진 삭제. 지운 경로를 돌려준다 (파일 정리용) */
    public String removeDetailImage(int index) {
        if (index < 0 || index >= detailImages.size()) {
            throw new IllegalArgumentException("없는 사진입니다");
        }
        return detailImages.remove(index);
    }

    /** 숨김/노출 (설계 결정 ⑮: 삭제 대신 숨김. 단종 머신도 숨김) */
    public void changeVisible(boolean visible) {
        this.visible = visible;
    }

    /** 이미지 교체. 이전 이미지 URL 을 돌려준다 (파일 정리용) */
    public String replaceImage(String imageUrl) {
        String old = this.imageUrl;
        this.imageUrl = imageUrl;
        return old;
    }

    /** 설명 문구와 상세 이미지 (초기 데이터용) */
    public void describe(String detailHtml, List<String> detailImages) {
        this.detailHtml = detailHtml;
        this.detailImages.clear();
        this.detailImages.addAll(detailImages);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSummary() { return summary; }
    public String getImageUrl() { return imageUrl; }
    public String getDetailHtml() { return detailHtml; }
    public List<String> getDetailImages() { return detailImages; }
    public boolean isVisible() { return visible; }
    public int getSortOrder() { return sortOrder; }
}
