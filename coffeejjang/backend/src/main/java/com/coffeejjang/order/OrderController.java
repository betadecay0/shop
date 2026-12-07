package com.coffeejjang.order;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coffeejjang.order.dto.OrderLookupRequest;
import com.coffeejjang.order.dto.OrderRequest;
import com.coffeejjang.order.dto.OrderResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody OrderRequest req) {
        return orderService.create(req);
    }

    /**
     * 비회원 주문조회. 비밀번호를 URL 에 노출하지 않으려고 GET 대신 POST 로 받는다.
     */
    @PostMapping("/lookup")
    public OrderResponse lookup(@Valid @RequestBody OrderLookupRequest req) {
        return orderService.lookup(req);
    }
}
