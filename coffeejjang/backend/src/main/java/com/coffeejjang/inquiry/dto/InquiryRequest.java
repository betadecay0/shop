package com.coffeejjang.inquiry.dto;

import com.coffeejjang.inquiry.InquiryType;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record InquiryRequest(
        @NotNull(message = "문의 종류가 없습니다") InquiryType type,
        Long machineId,
        Long productId,
        @NotBlank(message = "이름을 입력하세요") @Size(max = 50) String name,
        @NotBlank(message = "연락처를 입력하세요")
        @Pattern(regexp = "^[0-9-]{9,13}$", message = "연락처 형식이 올바르지 않습니다") String phone,
        @Email(message = "이메일 형식이 올바르지 않습니다") @Size(max = 100) String email,
        @Size(max = 100) String company,
        @Size(max = 50) String region,
        @Size(max = 20) String dailyCups,
        @Size(max = 2000) String content,
        @AssertTrue(message = "개인정보 수집에 동의해야 합니다") boolean privacyAgreed) {
}
