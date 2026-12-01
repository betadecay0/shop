package com.coffeejjang.inquiry.dto;

import com.coffeejjang.inquiry.InquiryType;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 문의글 작성. 입력 항목은 기존 사이트(이름/메일/연락처/내용/동의) + 제목 + 글 비밀번호 */
public record InquiryRequest(
        @NotNull(message = "문의 종류를 선택하세요") InquiryType type,
        Long machineId,
        Long productId,
        @Size(max = 100, message = "제목은 100자 이하입니다") String title,
        @NotBlank(message = "이름을 입력하세요") @Size(max = 50) String name,
        @NotBlank(message = "연락처를 입력하세요")
        @Pattern(regexp = "^[0-9-]{9,13}$", message = "연락처 형식이 올바르지 않습니다") String phone,
        @Email(message = "이메일 형식이 올바르지 않습니다") @Size(max = 100) String email,
        @Size(max = 100) String company,
        @Size(max = 50) String region,
        @Size(max = 20) String dailyCups,
        @Size(max = 5000, message = "내용은 5000자 이하입니다") String content,
        @NotBlank(message = "글 비밀번호를 입력하세요")
        @Size(min = 4, max = 20, message = "글 비밀번호는 4~20자입니다") String password,
        @AssertTrue(message = "개인정보 수집에 동의해야 합니다") boolean privacyAgreed) {
}
