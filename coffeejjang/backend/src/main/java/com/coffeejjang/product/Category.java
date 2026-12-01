package com.coffeejjang.product;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

/**
 * 상품 카테고리. 대분류/소분류를 한 테이블에서 자기참조(parent)로 표현한다.
 * parent 가 NULL 이면 대분류.  (설계 결정 ③)
 */
@Entity
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    @OneToMany(mappedBy = "parent")
    @OrderBy("sortOrder ASC")
    private List<Category> children = new ArrayList<>();

    /** URL 에서 쓰는 영문 코드. 예: coffee-bean */
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 50)
    private String name;

    private int sortOrder;

    private boolean visible = true;

    protected Category() {}

    public Category(Category parent, String code, String name, int sortOrder) {
        this.parent = parent;
        this.code = code;
        this.name = name;
        this.sortOrder = sortOrder;
        if (parent != null) {
            parent.children.add(this);
        }
    }

    public boolean isRoot() { return parent == null; }

    public Long getId() { return id; }
    public Category getParent() { return parent; }
    public List<Category> getChildren() { return children; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public int getSortOrder() { return sortOrder; }
    public boolean isVisible() { return visible; }
}
