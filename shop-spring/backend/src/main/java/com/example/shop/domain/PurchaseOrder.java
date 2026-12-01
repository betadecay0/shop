package com.example.shop.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

/** 주문. (ORDER는 SQL 예약어라 PurchaseOrder로 이름 붙임) */
@Entity
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    private String memo;

    @Column(nullable = false)
    private String payMethod;

    private int totalAmount;

    private LocalDateTime createdAt = LocalDateTime.now();

    protected PurchaseOrder() {}

    public PurchaseOrder(String memo, String payMethod) {
        this.memo = memo;
        this.payMethod = payMethod;
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        totalAmount += item.getAmount();
    }

    public Long getId() { return id; }
    public List<OrderItem> getItems() { return items; }
    public String getMemo() { return memo; }
    public String getPayMethod() { return payMethod; }
    public int getTotalAmount() { return totalAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
