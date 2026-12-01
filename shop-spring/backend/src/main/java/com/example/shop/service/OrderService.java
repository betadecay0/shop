package com.example.shop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.shop.domain.OrderItem;
import com.example.shop.domain.Product;
import com.example.shop.domain.PurchaseOrder;
import com.example.shop.dto.OrderRequest;
import com.example.shop.dto.OrderResponse;
import com.example.shop.exception.NotFoundException;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.PurchaseOrderRepository;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final PurchaseOrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(PurchaseOrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse create(OrderRequest req) {
        PurchaseOrder order = new PurchaseOrder(req.memo(), req.payMethod());
        for (OrderRequest.Item item : req.items()) {
            Product product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new NotFoundException("상품이 없습니다: " + item.productId()));
            order.addItem(new OrderItem(product, item.quantity(), item.option()));
        }
        return OrderResponse.from(orderRepository.save(order));
    }

    public OrderResponse get(Long id) {
        return orderRepository.findById(id)
                .map(OrderResponse::from)
                .orElseThrow(() -> new NotFoundException("주문이 없습니다"));
    }
}
