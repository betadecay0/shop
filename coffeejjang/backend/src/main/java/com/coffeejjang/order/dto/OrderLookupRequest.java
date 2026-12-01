package com.coffeejjang.order.dto;

import jakarta.validation.constraints.NotBlank;

/** 비회원 주문조회: 주문번호 + 주문할 때 정한 비밀번호 */
public record OrderLookupRequest(
        @NotBlank(message = "주문번호를 입력하세요") String orderNo,
        @NotBlank(message = "비밀번호를 입력하세요") String password) {
}
