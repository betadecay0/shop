package com.coffeejjang.inquiry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 손님 댓글. 글 비밀번호로 본인 확인 */
public record CommentRequest(
        @NotBlank(message = "글 비밀번호를 입력하세요") String password,
        @NotBlank(message = "댓글 내용을 입력하세요") @Size(max = 2000, message = "댓글은 2000자 이하입니다") String content) {
}
