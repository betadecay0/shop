package com.coffeejjang.installcase;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import com.coffeejjang.global.dto.PageResponse;

/** 설치사례 게시판 (읽기 전용 공개 API) */
@RestController
@RequestMapping("/api/cases")
public class InstallCaseController {

    /** 기존 사이트와 같이 한 페이지 20건 */
    static final int PAGE_SIZE = 20;

    public record CaseListItem(Long id, String title, String thumbnail, LocalDateTime postedAt) {}
    public record CaseDetail(Long id, String title, String content, List<String> images, LocalDateTime postedAt) {}

    private final InstallCaseRepository repository;

    public InstallCaseController(InstallCaseRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @Transactional(readOnly = true) // 사진 목록(지연 로딩)에서 첫 장을 꺼낸다
    public PageResponse<CaseListItem> list(@RequestParam(defaultValue = "0") int page) {
        var result = repository.findAllByOrderByPostedAtDescIdDesc(PageRequest.of(Math.max(page, 0), PAGE_SIZE))
                .map(c -> new CaseListItem(c.getId(), c.getTitle(),
                        c.getImages().isEmpty() ? null : c.getImages().get(0), c.getPostedAt()));
        return PageResponse.from(result);
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public CaseDetail detail(@PathVariable Long id) {
        InstallCase c = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "없는 글입니다"));
        return new CaseDetail(c.getId(), c.getTitle(), c.getContent(), List.copyOf(c.getImages()), c.getPostedAt());
    }
}
