package com.coffeejjang.order;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coffeejjang.global.exception.NotFoundException;
import com.coffeejjang.order.dto.OrderLookupRequest;
import com.coffeejjang.order.dto.OrderRequest;
import com.coffeejjang.order.dto.OrderResponse;
import com.coffeejjang.product.Product;
import com.coffeejjang.product.ProductRepository;

@Service
@Transactional(readOnly = true)
public class OrderService {

    /** TODO: 배송비 정책 클라이언트 확인 후 반영 (지금은 무료) */
    private static final int SHIPPING_FEE = 0;

    private static final DateTimeFormatter ORDER_NO_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PurchaseOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public OrderService(PurchaseOrderRepository orderRepository, ProductRepository productRepository,
                        PasswordEncoder passwordEncoder) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public OrderResponse create(OrderRequest req) {
        // TODO: 로그인 기능 추가 후 회원 주문이면 member 연결, guestPassword 생략 가능
        PurchaseOrder order = new PurchaseOrder(newOrderNo(), null, passwordEncoder.encode(req.guestPassword()),
                req.ordererName(), req.ordererPhone(), req.ordererEmail(),
                req.receiverName(), req.receiverPhone(), req.zipcode(), req.address(), req.addressDetail(),
                req.memo(), req.payMethod());

        for (OrderRequest.Item item : req.items()) {
            Product product = productRepository.findById(item.productId())
                    .filter(Product::isVisible)
                    .orElseThrow(() -> new NotFoundException("판매 중인 상품이 아닙니다: " + item.productId()));
            order.addItem(new OrderItem(product, item.quantity(), item.option()));
        }
        order.setShippingFee(SHIPPING_FEE);

        return OrderResponse.from(orderRepository.save(order));
    }

    /** 비회원 주문조회. 주문번호가 없거나 비밀번호가 틀리면 같은 메시지 (어느 쪽이 틀렸는지 알려주지 않음) */
    public OrderResponse lookup(OrderLookupRequest req) {
        return orderRepository.findByOrderNo(req.orderNo().trim())
                .filter(o -> o.isGuestOrder() && passwordEncoder.matches(req.password(), o.getGuestPassword()))
                .map(OrderResponse::from)
                .orElseThrow(() -> new NotFoundException("주문번호 또는 비밀번호가 올바르지 않습니다"));
    }

    private String newOrderNo() {
        return LocalDateTime.now().format(ORDER_NO_TIME) + "-" + String.format("%04d", RANDOM.nextInt(10000));
    }
}
