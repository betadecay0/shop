package com.coffeejjang.order.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.coffeejjang.order.OrderItem;
import com.coffeejjang.order.PurchaseOrder;

public record OrderResponse(
        String orderNo, String status, String statusLabel, List<Item> items,
        String ordererName, String receiverName, String receiverPhone, String zipcode, String address,
        String addressDetail, String memo, String payMethod,
        int itemsAmount, int shippingFee, int totalAmount, String trackingNo, LocalDateTime createdAt) {

    /** 주문 당시 스냅샷(상품명/단가) 기준으로 내려준다 */
    public record Item(Long productId, String productName, int unitPrice, int quantity, String option, int amount) {
        static Item from(OrderItem i) {
            return new Item(i.getProduct() == null ? null : i.getProduct().getId(), i.getProductName(),
                    i.getUnitPrice(), i.getQuantity(), i.getOptionText(), i.getAmount());
        }
    }

    public static OrderResponse from(PurchaseOrder o) {
        return new OrderResponse(o.getOrderNo(), o.getStatus().name(), o.getStatus().getLabel(),
                o.getItems().stream().map(Item::from).toList(),
                o.getOrdererName(), o.getReceiverName(), o.getReceiverPhone(), o.getZipcode(), o.getAddress(),
                o.getAddressDetail(), o.getMemo(), o.getPayMethod(),
                o.getItemsAmount(), o.getShippingFee(), o.getTotalAmount(), o.getTrackingNo(), o.getCreatedAt());
    }
}
