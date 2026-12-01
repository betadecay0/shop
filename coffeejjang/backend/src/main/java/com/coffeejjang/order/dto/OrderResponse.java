package com.coffeejjang.order.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.coffeejjang.order.OrderItem;
import com.coffeejjang.order.PurchaseOrder;

public record OrderResponse(Long id, List<Item> items, String payMethod, int totalAmount, LocalDateTime createdAt) {

    public record Item(Long productId, String productName, int quantity, String option, int amount) {
        static Item from(OrderItem i) {
            return new Item(i.getProduct().getId(), i.getProduct().getName(), i.getQuantity(), i.getOption(),
                    i.getAmount());
        }
    }

    public static OrderResponse from(PurchaseOrder o) {
        return new OrderResponse(o.getId(), o.getItems().stream().map(Item::from).toList(), o.getPayMethod(),
                o.getTotalAmount(), o.getCreatedAt());
    }
}
