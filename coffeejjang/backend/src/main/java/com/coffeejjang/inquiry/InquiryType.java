package com.coffeejjang.inquiry;

public enum InquiryType {
    RENTAL("임대문의"),
    BULK("대량구매문의"),
    AS("A/S문의"),
    PRODUCT("상품문의");

    private final String label;

    InquiryType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
