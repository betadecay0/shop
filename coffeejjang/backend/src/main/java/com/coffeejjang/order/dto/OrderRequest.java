package com.coffeejjang.order.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 주문 요청. 가격은 받지 않고 서버가 DB 가격으로 계산한다 (클라이언트 금액 위변조 방지).
 * 지금은 로그인 기능 전이라 모든 주문이 비회원 주문 → guestPassword 필수.
 */
public record OrderRequest(
        @NotEmpty(message = "주문 상품이 없습니다") List<@Valid Item> items,

        @NotBlank(message = "주문자 이름을 입력하세요") @Size(max = 50) String ordererName,
        @NotBlank(message = "주문자 연락처를 입력하세요")
        @Pattern(regexp = "^[0-9-]{9,13}$", message = "주문자 연락처 형식이 올바르지 않습니다") String ordererPhone,
        @Email(message = "이메일 형식이 올바르지 않습니다") @Size(max = 100) String ordererEmail,

        @NotBlank(message = "받는 분 이름을 입력하세요") @Size(max = 50) String receiverName,
        @NotBlank(message = "받는 분 연락처를 입력하세요")
        @Pattern(regexp = "^[0-9-]{9,13}$", message = "받는 분 연락처 형식이 올바르지 않습니다") String receiverPhone,
        @NotBlank(message = "우편번호를 입력하세요") @Size(max = 10) String zipcode,
        @NotBlank(message = "주소를 입력하세요") @Size(max = 255) String address,
        @Size(max = 255) String addressDetail,
        @Size(max = 255) String memo,

        @NotBlank(message = "결제수단을 선택하세요") String payMethod,
        @NotBlank(message = "주문조회 비밀번호를 입력하세요")
        @Size(min = 4, max = 20, message = "주문조회 비밀번호는 4~20자입니다") String guestPassword) {

    public record Item(
            @NotNull Long productId,
            @Min(value = 1, message = "수량은 1개 이상이어야 합니다")
            @Max(value = 999, message = "수량은 999개 이하여야 합니다") int quantity,
            @Size(max = 100) String option) {
    }
}
