package com.coffeejjang.inquiry;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.coffeejjang.global.dto.PageResponse;
import com.coffeejjang.inquiry.dto.AdminCommentRequest;
import com.coffeejjang.inquiry.dto.AdminInquiryDetail;
import com.coffeejjang.inquiry.dto.AdminInquiryListItem;
import com.coffeejjang.inquiry.dto.AdminUpdateRequest;

import jakarta.validation.Valid;

/** 관리자 문의 관리. /api/admin/** 는 SecurityConfig 에서 ADMIN 만 접근 가능 */
@RestController
@RequestMapping("/api/admin/inquiries")
public class AdminInquiryController {

    private final InquiryService inquiryService;

    public AdminInquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    /** 목록. ?status=RECEIVED 면 답변대기만 */
    @GetMapping
    public PageResponse<AdminInquiryListItem> list(@RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(required = false) InquiryStatus status) {
        return inquiryService.adminList(page, status);
    }

    @GetMapping("/{id}")
    public AdminInquiryDetail detail(@PathVariable Long id) {
        return inquiryService.adminDetail(id);
    }

    /** 답변 댓글 (+ 첨부) */
    @PostMapping(value = "/{id}/comments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AdminInquiryDetail reply(@PathVariable Long id, @Valid @RequestPart("data") AdminCommentRequest req,
                                    @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return inquiryService.addAdminComment(id, req, files);
    }

    /** 상태 변경 / 내부 메모 */
    @PatchMapping("/{id}")
    public AdminInquiryDetail update(@PathVariable Long id, @Valid @RequestBody AdminUpdateRequest req) {
        return inquiryService.adminUpdate(id, req);
    }

    @GetMapping("/{id}/attachments/{attachmentId}")
    public ResponseEntity<Resource> download(@PathVariable Long id, @PathVariable Long attachmentId) {
        InquiryService.DownloadFile f = inquiryService.adminDownload(id, attachmentId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(f.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(f.name(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(f.resource());
    }
}
