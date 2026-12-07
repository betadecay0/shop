package com.coffeejjang.inquiry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminCommentRequest(
        @NotBlank(message = "답변 내용을 입력하세요") @Size(max = 5000, message = "답변은 5000자 이하입니다") String content) {
}
