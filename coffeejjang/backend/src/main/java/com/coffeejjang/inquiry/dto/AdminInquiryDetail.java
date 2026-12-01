package com.coffeejjang.inquiry.dto;

import com.coffeejjang.inquiry.Inquiry;

/** 관리자 상세: 손님이 보는 상세 + 상태 코드 + 내부 메모 */
public record AdminInquiryDetail(InquiryDetail inquiry, String statusCode, String adminMemo) {
    public static AdminInquiryDetail from(Inquiry i) {
        return new AdminInquiryDetail(InquiryDetail.from(i), i.getStatus().name(), i.getAdminMemo());
    }
}
