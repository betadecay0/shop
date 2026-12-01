package com.coffeejjang.inquiry.dto;

import com.coffeejjang.inquiry.InquiryStatus;

import jakarta.validation.constraints.Size;

/** 관리자: 상태 변경 / 내부 메모 수정 (보낸 값만 바꿈) */
public record AdminUpdateRequest(InquiryStatus status, @Size(max = 5000) String adminMemo) {
}
