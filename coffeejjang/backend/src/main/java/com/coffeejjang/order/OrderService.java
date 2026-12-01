package com.coffeejjang.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coffeejjang.global.exception.NotFoundException;
import com.coffeejjang.order.dto.OrderRequest;
import com.coffeejjang.order.dto.OrderResponse;
import com.coffeejjang.product.Product;
import com.coffeejjang.product.ProductRepository;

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
