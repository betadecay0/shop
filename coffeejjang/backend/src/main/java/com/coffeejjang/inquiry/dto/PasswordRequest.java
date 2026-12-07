package com.coffeejjang.inquiry.dto;

import jakarta.validation.constraints.NotBlank;

/** 비밀글 열람 / 첨부파일 다운로드용 */
public record PasswordRequest(@NotBlank(message = "글 비밀번호를 입력하세요") String password) {
}
