package com.coffeejjang.inquiry.dto;

import java.time.LocalDateTime;

import com.coffeejjang.inquiry.Inquiry;

/** 작성 직후 응답 */
public record InquiryResponse(Long id, String type, String typeLabel, String status, LocalDateTime createdAt) {
    public static InquiryResponse from(Inquiry i) {
        return new InquiryResponse(i.getId(), i.getType().name(), i.getType().getLabel(),
                i.getStatus().getLabel(), i.getCreatedAt());
    }
}
