package com.coffeejjang.machine;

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

    @Lob
    private String detailHtml;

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

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSummary() { return summary; }
    public String getImageUrl() { return imageUrl; }
    public String getDetailHtml() { return detailHtml; }
    public boolean isVisible() { return visible; }
    public int getSortOrder() { return sortOrder; }
}
