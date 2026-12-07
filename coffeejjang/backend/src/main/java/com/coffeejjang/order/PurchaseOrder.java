package com.coffeejjang.order;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.coffeejjang.member.Member;

import jakarta.persistence.*;

/**
 * 주문. 테이블명은 orders (ORDER 는 SQL 예약어).
 * 회원 주문이면 member 가 있고, 비회원 주문이면 member 가 NULL 이고 guestPassword 로 조회한다. (설계 결정 ④)
 */
@Entity
@Table(name = "orders")
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 손님에게 보여주는 주문번호. 예: 20261201153012-4821 */
    @Column(nullable = false, unique = true, length = 30)
    private String orderNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    /** 비회원 주문조회용 비밀번호 (BCrypt 해시) */
    private String guestPassword;

    @Column(nullable = false, length = 50)
    private String ordererName;
    @Column(nullable = false, length = 20)
    private String ordererPhone;
    @Column(length = 100)
    private String ordererEmail;

    @Column(nullable = false, length = 50)
    private String receiverName;
    @Column(nullable = false, length = 20)
    private String receiverPhone;
    @Column(nullable = false, length = 10)
    private String zipcode;
    @Column(nullable = false)
    private String address;
    private String addressDetail;
    private String memo;

    @Column(nullable = false, length = 20)
    private String payMethod;

    private int itemsAmount;
    private int shippingFee;
    private int totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.ORDERED;

    @Column(length = 50)
    private String trackingNo;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();

    protected PurchaseOrder() {}

    public PurchaseOrder(String orderNo, Member member, String guestPassword,
                         String ordererName, String ordererPhone, String ordererEmail,
                         String receiverName, String receiverPhone, String zipcode, String address,
                         String addressDetail, String memo, String payMethod) {
        this.orderNo = orderNo;
        this.member = member;
        this.guestPassword = guestPassword;
        this.ordererName = ordererName;
        this.ordererPhone = ordererPhone;
        this.ordererEmail = ordererEmail;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.zipcode = zipcode;
        this.address = address;
        this.addressDetail = addressDetail;
        this.memo = memo;
        this.payMethod = payMethod;
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        itemsAmount += item.getAmount();
        totalAmount = itemsAmount + shippingFee;
    }

    public void setShippingFee(int shippingFee) {
        this.shippingFee = shippingFee;
        this.totalAmount = itemsAmount + shippingFee;
    }

    public boolean isGuestOrder() { return member == null; }

    public Long getId() { return id; }
    public String getOrderNo() { return orderNo; }
    public Member getMember() { return member; }
    public String getGuestPassword() { return guestPassword; }
    public String getOrdererName() { return ordererName; }
    public String getOrdererPhone() { return ordererPhone; }
    public String getOrdererEmail() { return ordererEmail; }
    public String getReceiverName() { return receiverName; }
    public String getReceiverPhone() { return receiverPhone; }
    public String getZipcode() { return zipcode; }
    public String getAddress() { return address; }
    public String getAddressDetail() { return addressDetail; }
    public String getMemo() { return memo; }
    public String getPayMethod() { return payMethod; }
    public int getItemsAmount() { return itemsAmount; }
    public int getShippingFee() { return shippingFee; }
    public int getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public String getTrackingNo() { return trackingNo; }
    public List<OrderItem> getItems() { return items; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
