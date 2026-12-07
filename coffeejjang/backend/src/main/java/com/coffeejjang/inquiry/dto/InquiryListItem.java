package com.coffeejjang.inquiry.dto;

import java.time.LocalDateTime;

import com.coffeejjang.inquiry.Inquiry;

/** 게시판 목록 한 줄. 비밀글이라 작성자 이름은 가린다 (홍길동 → 홍*동) */
public record InquiryListItem(Long id, String typeLabel, String title, String writer, String status,
                              int commentCount, boolean hasAttachment, LocalDateTime createdAt) {

    public static InquiryListItem from(Inquiry i) {
        return new InquiryListItem(i.getId(), i.getType().getLabel(), i.getTitle(), mask(i.getName()),
                i.getStatus().getLabel(), i.getComments().size(), !i.getAttachments().isEmpty(), i.getCreatedAt());
    }

    static String mask(String name) {
        if (name == null || name.isEmpty()) return "";
        if (name.length() == 1) return "*";
        if (name.length() == 2) return name.charAt(0) + "*";
        return name.charAt(0) + "*".repeat(name.length() - 2) + name.charAt(name.length() - 1);
    }
}
