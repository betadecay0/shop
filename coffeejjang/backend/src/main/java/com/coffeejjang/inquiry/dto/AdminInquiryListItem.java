package com.coffeejjang.inquiry.dto;

import java.time.LocalDateTime;

import com.coffeejjang.inquiry.Inquiry;

/** 관리자 목록 한 줄 (이름·연락처를 가리지 않음) */
public record AdminInquiryListItem(Long id, String type, String typeLabel, String title, String name, String phone,
                                   String company, String status, String statusLabel, int commentCount,
                                   boolean hasAttachment, LocalDateTime createdAt) {
    public static AdminInquiryListItem from(Inquiry i) {
        return new AdminInquiryListItem(i.getId(), i.getType().name(), i.getType().getLabel(), i.getTitle(),
                i.getName(), i.getPhone(), i.getCompany(), i.getStatus().name(), i.getStatus().getLabel(),
                i.getComments().size(), !i.getAttachments().isEmpty(), i.getCreatedAt());
    }
}
