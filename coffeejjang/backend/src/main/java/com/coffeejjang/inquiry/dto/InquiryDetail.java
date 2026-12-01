package com.coffeejjang.inquiry.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.coffeejjang.inquiry.Inquiry;
import com.coffeejjang.inquiry.InquiryAttachment;
import com.coffeejjang.inquiry.InquiryComment;

/** 문의 상세 (비밀번호 확인 후). 본문 첨부와 댓글별 첨부를 나눠서 내려준다. */
public record InquiryDetail(
        Long id, String type, String typeLabel, String title, String status,
        String name, String phone, String email, String company, String region, String dailyCups,
        String machineName, String productName, String content, LocalDateTime createdAt,
        List<Attachment> attachments, List<Comment> comments) {

    public record Attachment(Long id, String name, String contentType, long size) {
        static Attachment from(InquiryAttachment a) {
            return new Attachment(a.getId(), a.getOriginalName(), a.getContentType(), a.getSize());
        }
    }

    public record Comment(Long id, String writerType, String writerName, String content, LocalDateTime createdAt,
                          List<Attachment> attachments) {
    }

    public static InquiryDetail from(Inquiry i) {
        List<Comment> comments = i.getComments().stream()
                .map((InquiryComment c) -> new Comment(c.getId(), c.getWriterType().name(), c.getWriterName(),
                        c.getContent(), c.getCreatedAt(),
                        i.attachmentsOf(c).stream().map(Attachment::from).toList()))
                .toList();
        return new InquiryDetail(i.getId(), i.getType().name(), i.getType().getLabel(), i.getTitle(),
                i.getStatus().getLabel(), i.getName(), i.getPhone(), i.getEmail(), i.getCompany(), i.getRegion(),
                i.getDailyCups(), i.getMachine() == null ? null : i.getMachine().getName(),
                i.getProduct() == null ? null : i.getProduct().getName(), i.getContent(), i.getCreatedAt(),
                i.bodyAttachments().stream().map(Attachment::from).toList(), comments);
    }
}
