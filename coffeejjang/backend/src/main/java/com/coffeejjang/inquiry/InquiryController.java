package com.coffeejjang.inquiry;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coffeejjang.inquiry.dto.InquiryRequest;
import com.coffeejjang.inquiry.dto.InquiryResponse;

import jakarta.validation.Valid;

/** 문의 접수 (임대 / 대량구매 / AS / 상품문의). 목록·답변은 관리자 기능에서. */
@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

    private final InquiryService inquiryService;

    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @PostMapping
    public ResponseEntity<InquiryResponse> create(@Valid @RequestBody InquiryRequest req) {
        InquiryResponse res = inquiryService.create(req);
        return ResponseEntity.created(URI.create("/api/inquiries/" + res.id())).body(res);
    }
}
