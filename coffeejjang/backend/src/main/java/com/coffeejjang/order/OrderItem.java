package com.coffeejjang.order;

import com.coffeejjang.product.Product;

import jakarta.persistence.*;

/**
 * 주문상품. 주문 시점의 상품명·가격을 스냅샷으로 저장한다. (설계 결정 ⑤)
 * → 나중에 상품 가격이 바뀌거나 상품이 삭제돼도 주문 내역·환불 금액·정산이 그대로 유지된다.
 */
@Entity
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private PurchaseOrder order;

    /** 원본 상품. 상품이 삭제되면 NULL 이 될 수 있다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    /** 스냅샷: 주문 당시 상품명 */
    @Column(nullable = false, length = 100)
    private String productName;

    /** 스냅샷: 주문 당시 단가 */
    private int unitPrice;

    private int quantity;

    @Column(length = 100)
    private String optionText;

    /** unitPrice × quantity */
    private int amount;

    protected OrderItem() {}

    public OrderItem(Product product, int quantity, String optionText) {
        this.product = product;
        this.productName = product.getName();
        this.unitPrice = product.getPrice();
        this.quantity = quantity;
        this.optionText = optionText;
        this.amount = unitPrice * quantity;
    }

    void setOrder(PurchaseOrder order) { this.order = order; }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public String getProductName() { return productName; }
    public int getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public String getOptionText() { return optionText; }
    public int getAmount() { return amount; }
}
