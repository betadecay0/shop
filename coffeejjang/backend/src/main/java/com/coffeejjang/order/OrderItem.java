package com.coffeejjang.order;

import jakarta.persistence.*;

import com.coffeejjang.product.Product;

@Entity
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private PurchaseOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Product product;

    private int quantity;

    /** 분쇄 옵션 등 (예: "홀빈") */
    @Column(name = "item_option")
    private String option;

    /** 주문 시점 가격 × 수량. 상품 가격이 바뀌어도 주문 금액은 유지된다. */
    private int amount;

    protected OrderItem() {}

    public OrderItem(Product product, int quantity, String option) {
        this.product = product;
        this.quantity = quantity;
        this.option = option;
        this.amount = product.getPrice() * quantity;
    }

    void setOrder(PurchaseOrder order) { this.order = order; }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public String getOption() { return option; }
    public int getAmount() { return amount; }
}
