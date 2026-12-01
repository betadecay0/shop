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

    /** 상품코드. 예: tbag02 */
    @Column(nullable = false, unique = true, length = 50)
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

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<ProductImage> images = new ArrayList<>();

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

    public void addImage(String url) {
        images.add(new ProductImage(this, url, images.size()));
    }

    /** 대표 이미지 (첫 번째). 없으면 null */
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
    public List<ProductImage> getImages() { return images; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
