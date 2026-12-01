package com.coffeejjang.inquiry;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.coffeejjang.global.dto.PageResponse;
import com.coffeejjang.global.exception.NotFoundException;
import com.coffeejjang.inquiry.dto.AdminCommentRequest;
import com.coffeejjang.inquiry.dto.AdminInquiryDetail;
import com.coffeejjang.inquiry.dto.AdminInquiryListItem;
import com.coffeejjang.inquiry.dto.AdminUpdateRequest;
import com.coffeejjang.inquiry.dto.CommentRequest;
import com.coffeejjang.inquiry.dto.InquiryDetail;
import com.coffeejjang.inquiry.dto.InquiryListItem;
import com.coffeejjang.inquiry.dto.InquiryRequest;
import com.coffeejjang.inquiry.dto.InquiryResponse;
import com.coffeejjang.machine.Machine;
import com.coffeejjang.machine.MachineRepository;
import com.coffeejjang.product.Product;
import com.coffeejjang.product.ProductRepository;

@Service
@Transactional(readOnly = true)
public class InquiryService {

    private static final int PAGE_SIZE = 15;
    /** 비밀번호가 틀렸을 때와 글이 없을 때 같은 메시지 (어느 쪽인지 알려주지 않음) */
    private static final String ACCESS_DENIED = "글이 없거나 비밀번호가 올바르지 않습니다";

    private final InquiryRepository inquiryRepository;
    private final MachineRepository machineRepository;
    private final ProductRepository productRepository;
    private final InquiryFileStorage fileStorage;
    private final PasswordEncoder passwordEncoder;

    public InquiryService(InquiryRepository inquiryRepository, MachineRepository machineRepository,
                          ProductRepository productRepository, InquiryFileStorage fileStorage,
                          PasswordEncoder passwordEncoder) {
        this.inquiryRepository = inquiryRepository;
        this.machineRepository = machineRepository;
        this.productRepository = productRepository;
        this.fileStorage = fileStorage;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResponse<InquiryListItem> list(int page) {
        return PageResponse.from(inquiryRepository
                .findAllByOrderByIdDesc(PageRequest.of(Math.max(page, 0), PAGE_SIZE))
                .map(InquiryListItem::from));
    }

    @Transactional
    public InquiryResponse create(InquiryRequest req, List<MultipartFile> files) {
        fileStorage.validate(files);

        Machine machine = req.machineId() == null ? null : machineRepository.findById(req.machineId())
                .orElseThrow(() -> new NotFoundException("머신이 없습니다"));
        Product product = req.productId() == null ? null : productRepository.findById(req.productId())
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));

        // TODO: 로그인 기능 추가 후 회원이면 member 연결
        Inquiry inquiry = new Inquiry(req.type(), null, machine, product, titleOf(req),
                passwordEncoder.encode(req.password()), req.name(), req.phone(), blankToNull(req.email()),
                req.company(), req.region(), req.dailyCups(), req.content(), req.privacyAgreed());

        List<StoredFile> stored = fileStorage.store(files);
        try {
            stored.forEach(inquiry::attach);
            return InquiryResponse.from(inquiryRepository.save(inquiry));
        } catch (RuntimeException e) {
            fileStorage.deleteQuietly(stored);
            throw e;
        }
    }

    /** 비밀글 열람 */
    public InquiryDetail detail(Long id, String password) {
        return InquiryDetail.from(authorized(id, password));
    }

    /** 손님 댓글 (+ 첨부) */
    @Transactional
    public InquiryDetail addGuestComment(Long id, CommentRequest req, List<MultipartFile> files) {
        fileStorage.validate(files);
        Inquiry inquiry = authorized(id, req.password());

        InquiryComment comment = inquiry.addComment(WriterType.GUEST, inquiry.getName(), req.content());
        List<StoredFile> stored = fileStorage.store(files);
        try {
            stored.forEach(f -> inquiry.attach(comment, f));
            inquiryRepository.flush();
            return InquiryDetail.from(inquiry);
        } catch (RuntimeException e) {
            fileStorage.deleteQuietly(stored);
            throw e;
        }
    }

    /** 첨부파일 다운로드. 다른 글의 파일 id 로 접근하지 못하게 글 id 와 함께 확인 */
    public DownloadFile download(Long id, Long attachmentId, String password) {
        return fileOf(authorized(id, password), attachmentId);
    }

    public record DownloadFile(org.springframework.core.io.Resource resource, String name, String contentType) {
    }

    // ===== 관리자 (/api/admin/** 는 SecurityConfig 에서 ADMIN 만 통과) =====

    public PageResponse<AdminInquiryListItem> adminList(int page, InquiryStatus status) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE);
        return PageResponse.from((status == null
                ? inquiryRepository.findAllByOrderByIdDesc(pageable)
                : inquiryRepository.findByStatusOrderByIdDesc(status, pageable))
                .map(AdminInquiryListItem::from));
    }

    public AdminInquiryDetail adminDetail(Long id) {
        return AdminInquiryDetail.from(find(id));
    }

    /** 관리자 답변 (+ 첨부). 답변하면 상태가 답변완료로 바뀐다 */
    @Transactional
    public AdminInquiryDetail addAdminComment(Long id, AdminCommentRequest req, List<MultipartFile> files) {
        fileStorage.validate(files);
        Inquiry inquiry = find(id);

        InquiryComment comment = inquiry.addComment(WriterType.ADMIN, "다솜코리아", req.content());
        List<StoredFile> stored = fileStorage.store(files);
        try {
            stored.forEach(f -> inquiry.attach(comment, f));
            inquiryRepository.flush();
            return AdminInquiryDetail.from(inquiry);
        } catch (RuntimeException e) {
            fileStorage.deleteQuietly(stored);
            throw e;
        }
    }

    @Transactional
    public AdminInquiryDetail adminUpdate(Long id, AdminUpdateRequest req) {
        Inquiry inquiry = find(id);
        if (req.status() != null) inquiry.changeStatus(req.status());
        if (req.adminMemo() != null) inquiry.updateAdminMemo(req.adminMemo());
        return AdminInquiryDetail.from(inquiry);
    }

    public DownloadFile adminDownload(Long id, Long attachmentId) {
        return fileOf(find(id), attachmentId);
    }

    private Inquiry find(Long id) {
        return inquiryRepository.findWithCommentsById(id)
                .orElseThrow(() -> new NotFoundException("문의가 없습니다"));
    }

    /** 다른 글의 파일 id 로 접근하지 못하게 글에 속한 파일인지 확인 */
    private DownloadFile fileOf(Inquiry inquiry, Long attachmentId) {
        InquiryAttachment a = inquiry.getAttachments().stream()
                .filter(x -> x.getId().equals(attachmentId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("파일이 없습니다"));
        return new DownloadFile(fileStorage.load(a.getStoredName()), a.getOriginalName(), a.getContentType());
    }

    // TODO: 비밀번호 무차별 대입 방지 (같은 IP 연속 실패 시 잠시 차단)
    private Inquiry authorized(Long id, String password) {
        Inquiry inquiry = inquiryRepository.findWithCommentsById(id)
                .orElseThrow(() -> new NotFoundException(ACCESS_DENIED));
        if (inquiry.getPassword() == null || !passwordEncoder.matches(password, inquiry.getPassword())) {
            throw new NotFoundException(ACCESS_DENIED);
        }
        return inquiry;
    }

    private static String titleOf(InquiryRequest req) {
        return req.title() == null || req.title().isBlank() ? req.type().getLabel() : req.title().trim();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
