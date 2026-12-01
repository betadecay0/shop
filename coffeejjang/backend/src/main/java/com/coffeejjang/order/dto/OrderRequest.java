package com.coffeejjang.order.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/** 주문 요청. 가격은 받지 않고 서버가 DB 가격으로 계산한다 (클라이언트 금액 위변조 방지). */
public record OrderRequest(
        @NotEmpty(message = "주문 상품이 없습니다") List<@Valid Item> items,
        String memo,
        @NotBlank(message = "결제수단을 선택하세요") String payMethod) {

    public record Item(
            @NotNull Long productId,
            @Min(value = 1, message = "수량은 1개 이상이어야 합니다") int quantity,
            String option) {
    }
}
