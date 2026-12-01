package com.coffeejjang.inquiry;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.coffeejjang.global.dto.PageResponse;
import com.coffeejjang.inquiry.dto.CommentRequest;
import com.coffeejjang.inquiry.dto.InquiryDetail;
import com.coffeejjang.inquiry.dto.InquiryListItem;
import com.coffeejjang.inquiry.dto.InquiryRequest;
import com.coffeejjang.inquiry.dto.InquiryResponse;
import com.coffeejjang.inquiry.dto.PasswordRequest;

import jakarta.validation.Valid;

/**
 * 1:1 문의 게시판 (전부 비밀글).
 * 비밀번호는 URL 에 남지 않도록 열람/다운로드도 POST 본문으로 받는다.
 */
@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

    private final InquiryService inquiryService;

    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    /** 목록 (제목·가린 작성자·상태만) */
    @GetMapping
    public PageResponse<InquiryListItem> list(@RequestParam(defaultValue = "0") int page) {
        return inquiryService.list(page);
    }

    /** 작성: multipart (data = JSON, files = 첨부 0~5개) */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<InquiryResponse> create(@Valid @RequestPart("data") InquiryRequest req,
                                                  @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        InquiryResponse res = inquiryService.create(req, files);
        return ResponseEntity.created(URI.create("/api/inquiries/" + res.id())).body(res);
    }

    /** 비밀글 열람 */
    @PostMapping("/{id}/view")
    public InquiryDetail view(@PathVariable Long id, @Valid @RequestBody PasswordRequest req) {
        return inquiryService.detail(id, req.password());
    }

    /** 손님 댓글 (+ 첨부) */
    @PostMapping(value = "/{id}/comments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public InquiryDetail comment(@PathVariable Long id, @Valid @RequestPart("data") CommentRequest req,
                                 @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return inquiryService.addGuestComment(id, req, files);
    }

    /** 첨부파일 다운로드 */
    @PostMapping("/{id}/attachments/{attachmentId}")
    public ResponseEntity<Resource> download(@PathVariable Long id, @PathVariable Long attachmentId,
                                             @Valid @RequestBody PasswordRequest req) {
        InquiryService.DownloadFile f = inquiryService.download(id, attachmentId, req.password());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(f.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(f.name(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(f.resource());
    }
}
