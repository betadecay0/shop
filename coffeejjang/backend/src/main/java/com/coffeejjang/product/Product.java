package com.coffeejjang.product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

/** 판매 상품 (원두, 티백, 국산차, 대용량추출기 등). 임대 머신은 Machine 으로 따로 관리. */
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    /**
     * 기존 사이트 상품코드. 예: tbag02
     * 기존 데이터에 같은 코드를 쓰는 상품이 있어서 유일값(unique)으로 두지 않는다. (설계 결정 ⑬)
     */
    @Column(length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    /** 부제. 예: 100 Tbag */
    @Column(length = 100)
    private String subtitle;

    @Column(length = 255)
    private String summary;

    private int price;

    @Lob
    private String detailHtml;

    private boolean visible = true;

    private boolean best;

    private int sortOrder;

    /** 기존 사이트 상품 페이지 주소. 1차에서는 구매를 여기로 보낸다 (설계 결정 ⑥) */
    @Column(length = 500)
    private String legacyUrl;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<ProductImage> images = new ArrayList<>();

    /** 상세정보 탭의 '제품상세보기' 이미지 경로 (기존 사이트 상세 이미지). 순서대로 보여준다. */
    @ElementCollection
    @CollectionTable(name = "product_detail_image", joinColumns = @JoinColumn(name = "product_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "url", nullable = false, length = 255)
    private List<String> detailImages = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    protected Product() {}

    public Product(Category category, String code, String name, String subtitle, String summary, int price,
                   boolean best, int sortOrder) {
        this.category = category;
        this.code = code;
        this.name = name;
        this.subtitle = subtitle;
        this.summary = summary;
        this.price = price;
        this.best = best;
        this.sortOrder = sortOrder;
    }

    public void describe(String detailHtml, String legacyUrl) {
        this.detailHtml = detailHtml;
        this.legacyUrl = legacyUrl;
        this.updatedAt = LocalDateTime.now();
    }

    /** 관리자 수정 */
    public void update(Category category, String code, String name, String subtitle, String summary, int price,
                       boolean best, int sortOrder) {
        this.category = category;
        this.code = code;
        this.name = name;
        this.subtitle = subtitle;
        this.summary = summary;
        this.price = price;
        this.best = best;
        this.sortOrder = sortOrder;
        this.updatedAt = LocalDateTime.now();
    }

    /** 숨김/노출 (설계 결정 ⑮: 삭제 대신 숨김) */
    public void changeVisible(boolean visible) {
        this.visible = visible;
        this.updatedAt = LocalDateTime.now();
    }

    /** 이미지 빼기. 빠진 이미지의 URL 을 돌려준다 (파일 정리용) */
    public String removeImage(Long imageId) {
        ProductImage target = images.stream().filter(i -> i.getId().equals(imageId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("이미지가 없습니다"));
        images.remove(target);
        reorderImages();
        return target.getUrl();
    }

    /** 대표 이미지로 (맨 앞으로) */
    public void makeMainImage(Long imageId) {
        ProductImage target = images.stream().filter(i -> i.getId().equals(imageId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("이미지가 없습니다"));
        images.remove(target);
        images.add(0, target);
        reorderImages();
    }

    private void reorderImages() {
        for (int i = 0; i < images.size(); i++) {
            images.get(i).changeSortOrder(i);
        }
    }

    public void addImage(String url) {
        images.add(new ProductImage(this, url, images.size()));
    }

    /** 대표 이미지 (첫 번째). 없으면 null */
    public void replaceDetailImages(List<String> urls) {
        detailImages.clear();
        detailImages.addAll(urls);
    }

    public String getMainImageUrl() {
        return images.isEmpty() ? null : images.get(0).getUrl();
    }

    public Long getId() { return id; }
    public Category getCategory() { return category; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getSubtitle() { return subtitle; }
    public String getSummary() { return summary; }
    public int getPrice() { return price; }
    public String getDetailHtml() { return detailHtml; }
    public boolean isVisible() { return visible; }
    public boolean isBest() { return best; }
    public int getSortOrder() { return sortOrder; }
    public String getLegacyUrl() { return legacyUrl; }
    public List<ProductImage> getImages() { return images; }
    public List<String> getDetailImages() { return detailImages; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
