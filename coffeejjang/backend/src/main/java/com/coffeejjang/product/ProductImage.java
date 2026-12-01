package com.coffeejjang.product;

import jakarta.persistence.*;

/** 상품 이미지. DB 에는 경로(URL)만 저장하고 파일은 서버 디스크/스토리지에 둔다. */
@Entity
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private String url;

    /** 0 = 대표 이미지 */
    private int sortOrder;

    protected ProductImage() {}

    ProductImage(Product product, String url, int sortOrder) {
        this.product = product;
        this.url = url;
        this.sortOrder = sortOrder;
    }

    void changeSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public Long getId() { return id; }
    public String getUrl() { return url; }
    public int getSortOrder() { return sortOrder; }
}
