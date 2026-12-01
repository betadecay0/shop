package com.coffeejjang.order;

public enum OrderStatus {
    ORDERED("주문접수"),
    PAID("결제완료"),
    PREPARING("배송준비"),
    SHIPPING("배송중"),
    DONE("배송완료"),
    CANCELLED("취소");

    private final String label;

    OrderStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
