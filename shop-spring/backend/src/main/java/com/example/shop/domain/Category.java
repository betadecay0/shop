package com.example.shop.domain;

/** 상품 카테고리. code는 URL/JSON에서 쓰는 값, label은 화면 표시용. */
public enum Category {
    BEAN("bean", "원두"),
    TEABAG("teabag", "티백커피"),
    TEA("tea", "국산차 추출용"),
    MACHINE("machine", "추출기");

    private final String code;
    private final String label;

    Category(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() { return code; }
    public String getLabel() { return label; }

    public static Category fromCode(String code) {
        for (Category c : values()) {
            if (c.code.equals(code)) return c;
        }
        throw new IllegalArgumentException("알 수 없는 카테고리: " + code);
    }
}
